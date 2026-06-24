package com.accounting.service;

import com.accounting.dto.*;
import com.accounting.dto.PosSaleResponse.PosSaleItemResponse;
import com.accounting.model.*;
import com.accounting.model.InventoryMovement.MovementType;
import com.accounting.model.PosSale.PaymentMethod;
import com.accounting.model.PosSale.SaleStatus;
import com.accounting.repository.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * PosService — handles every step of a POS checkout:
 *
 *  1. Validates cart items and stock availability
 *  2. Calculates subtotal / grand total
 *  3. Creates PosSale + PosSaleItem records
 *  4. Reduces inventory (ProductStock) and records InventoryMovement per item
 *  5. Creates double-entry journal entries (Transaction + TransactionEntry):
 *
 *     CASH SALE:
 *       DR  Cash/Bank Account          (grandTotal)
 *       CR  Sales Revenue Account      (grandTotal)
 *
 *     CREDIT SALE:
 *       DR  Accounts Receivable        (grandTotal)
 *       CR  Sales Revenue Account      (grandTotal)
 *
 *  6. Links PosSale → Transaction for full audit trail
 */
@Service
public class PosService {

    private final PosSaleRepository         posSaleRepository;
    private final ProductRepository         productRepository;
    private final ProductStockRepository    stockRepository;
    private final InventoryMovementRepository movementRepository;
    private final AccountRepository         accountRepository;
    private final CompanyRepository         companyRepository;
    private final PartyRepository           partyRepository;
    private final TransactionRepository     transactionRepository;
    private final TransactionEntryRepository entryRepository;
    private final UserRepository            userRepository;

    public PosService(
            PosSaleRepository         posSaleRepository,
            ProductRepository         productRepository,
            ProductStockRepository    stockRepository,
            InventoryMovementRepository movementRepository,
            AccountRepository         accountRepository,
            CompanyRepository         companyRepository,
            PartyRepository           partyRepository,
            TransactionRepository     transactionRepository,
            TransactionEntryRepository entryRepository,
            UserRepository            userRepository) {

        this.posSaleRepository   = posSaleRepository;
        this.productRepository   = productRepository;
        this.stockRepository     = stockRepository;
        this.movementRepository  = movementRepository;
        this.accountRepository   = accountRepository;
        this.companyRepository   = companyRepository;
        this.partyRepository     = partyRepository;
        this.transactionRepository = transactionRepository;
        this.entryRepository     = entryRepository;
        this.userRepository      = userRepository;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CHECKOUT  (the main POS operation)
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public PosSaleResponse checkout(PosCheckoutRequest req) {

        // 1. Load company
        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found: " + req.getCompanyId()));

        // 2. Load current user
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElse(null);

        // 3. Load customer (optional)
        Party customer = null;
        if (req.getCustomerId() != null) {
            customer = partyRepository.findById(req.getCustomerId())
                    .orElseThrow(() -> new RuntimeException("Customer not found: " + req.getCustomerId()));
            // Validate customer is not a pure vendor
            if (customer.getType() == PartyType.VENDOR) {
                throw new RuntimeException("A VENDOR party cannot be used as a customer in POS");
            }
        }

        // 4. Validate credit sales require a customer
        if (req.getPaymentMethod() == PaymentMethod.CREDIT && customer == null) {
            throw new RuntimeException("Credit sale requires a customer to be selected");
        }

        // 5. Validate cart and load products
        if (req.getItems() == null || req.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty. Add at least one product.");
        }

        // 6. Calculate totals and validate stock
        List<CartLine> cartLines = resolveCartLines(req.getItems(), company);
        BigDecimal subtotal = cartLines.stream()
                .map(CartLine::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal grandTotal = subtotal; // extend here if you add tax/discount later

        // 7. Resolve accounting accounts
        Account paymentAccount = resolvePaymentAccount(req, company);
        Account revenueAccount = resolveRevenueAccount(req, company);

        // 8. Generate invoice number
        String invoiceNumber = "POS-" + System.currentTimeMillis();

        // 9. Build description
        String customerPart = customer != null ? " — " + customer.getName() : " — Walk-in";
        String desc = "POS Sale " + invoiceNumber + customerPart
                + " (" + req.getPaymentMethod().name() + ")";

        // 10. Create double-entry journal transaction
        //     CASH : DR Cash/Bank   CR Sales Revenue
        //     CREDIT: DR A/Receivable CR Sales Revenue
        Transaction tx = new Transaction();
        tx.setDate(req.getDate());
        tx.setDescription(desc);
        tx.setCompany(company);
        tx.setCreatedBy(user);
        tx.setEntries(new ArrayList<>());
        Transaction savedTx = transactionRepository.save(tx);

        TransactionEntry dr = new TransactionEntry();
        dr.setTransaction(savedTx);
        dr.setAccount(paymentAccount);
        dr.setDebit(grandTotal);
        dr.setCredit(BigDecimal.ZERO);
        dr.setDescription(desc);
        entryRepository.save(dr);

        TransactionEntry cr = new TransactionEntry();
        cr.setTransaction(savedTx);
        cr.setAccount(revenueAccount);
        cr.setDebit(BigDecimal.ZERO);
        cr.setCredit(grandTotal);
        cr.setDescription(desc);
        entryRepository.save(cr);

        // 11. Create PosSale header
        PosSale sale = new PosSale();
        sale.setInvoiceNumber(invoiceNumber);
        sale.setDate(req.getDate());
        sale.setPaymentMethod(req.getPaymentMethod());
        sale.setStatus(SaleStatus.COMPLETED);
        sale.setSubtotal(subtotal);
        sale.setGrandTotal(grandTotal);
        sale.setNote(req.getNote());
        sale.setCustomer(customer);
        sale.setCompany(company);
        sale.setCreatedBy(user);
        sale.setLinkedTransaction(savedTx);
        sale.setItems(new ArrayList<>());

        PosSale savedSale = posSaleRepository.save(sale);

        // 12. Create line items, reduce stock, record inventory movements
        for (CartLine line : cartLines) {
            PosSaleItem item = new PosSaleItem();
            item.setPosSale(savedSale);
            item.setProduct(line.product);
            item.setQuantity(line.quantity);
            item.setUnitPrice(line.unitPrice);
            item.setLineTotal(line.lineTotal);
            savedSale.getItems().add(item);

            // Reduce stock
            reduceStock(line.product, company, line.quantity, line.unitPrice, savedSale, invoiceNumber, req.getDate());
        }

        posSaleRepository.save(savedSale);

        return toDto(savedSale);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // STOCK ADJUSTMENT  (opening stock, purchases, returns, manual corrections)
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public InventoryMovementResponse adjustStock(StockAdjustmentRequest req) {

        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (req.getQuantity() == 0) {
            throw new RuntimeException("Quantity must not be zero");
        }

        ProductStock stock = stockRepository
                .findByProductIdAndCompanyId(product.getId(), company.getId())
                .orElseGet(() -> {
                    ProductStock s = new ProductStock();
                    s.setProduct(product);
                    s.setCompany(company);
                    s.setQuantityOnHand(0);
                    s.setAverageCost(BigDecimal.ZERO);
                    return s;
                });

        int newQty = stock.getQuantityOnHand() + req.getQuantity();
        if (newQty < 0) {
            throw new RuntimeException(
                "Insufficient stock. Current: " + stock.getQuantityOnHand()
                + ", Requested reduction: " + Math.abs(req.getQuantity()));
        }

        // Update average cost when adding stock
        if (req.getQuantity() > 0 && req.getUnitCost() != null
                && req.getUnitCost().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal existingValue = stock.getAverageCost()
                    .multiply(BigDecimal.valueOf(stock.getQuantityOnHand()));
            BigDecimal newValue = req.getUnitCost()
                    .multiply(BigDecimal.valueOf(req.getQuantity()));
            BigDecimal newAvg = existingValue.add(newValue)
                    .divide(BigDecimal.valueOf(newQty), 4, RoundingMode.HALF_UP);
            stock.setAverageCost(newAvg);
        }

        stock.setQuantityOnHand(newQty);
        stockRepository.save(stock);

        InventoryMovement movement = new InventoryMovement();
        movement.setProduct(product);
        movement.setCompany(company);
        movement.setMovementType(req.getMovementType());
        movement.setQuantity(req.getQuantity());
        movement.setUnitCost(req.getUnitCost());
        movement.setDate(req.getDate());
        movement.setReference(req.getReference());
        movement.setNote(req.getNote());

        return toMovementDto(movementRepository.save(movement));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // QUERIES
    // ─────────────────────────────────────────────────────────────────────────

    public List<PosSaleResponse> getSalesByCompany(Long companyId) {
        return posSaleRepository.findByCompanyIdOrderByDateDesc(companyId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public PosSaleResponse getSaleById(Long id) {
        PosSale sale = posSaleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("POS sale not found: " + id));
        return toDto(sale);
    }

    public List<ProductStockResponse> getStockByCompany(Long companyId) {
        return stockRepository.findByCompanyId(companyId)
                .stream().map(this::toStockDto).collect(Collectors.toList());
    }

    public ProductStockResponse getStockByProduct(Long productId, Long companyId) {
        ProductStock stock = stockRepository.findByProductIdAndCompanyId(productId, companyId)
                .orElseGet(() -> {
                    // Return zero-stock response if no record yet
                    Product p = productRepository.findById(productId)
                            .orElseThrow(() -> new RuntimeException("Product not found"));
                    ProductStock s = new ProductStock();
                    s.setProduct(p);
                    s.setQuantityOnHand(0);
                    s.setAverageCost(BigDecimal.ZERO);
                    return s;
                });
        return toStockDto(stock);
    }

    public List<InventoryMovementResponse> getMovementsByCompany(Long companyId) {
        return movementRepository.findByCompanyIdOrderByDateDesc(companyId)
                .stream().map(this::toMovementDto).collect(Collectors.toList());
    }

    public List<InventoryMovementResponse> getMovementsByProduct(Long productId, Long companyId) {
        return movementRepository.findByProductIdAndCompanyIdOrderByDateDesc(productId, companyId)
                .stream().map(this::toMovementDto).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PRIVATE HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Validate cart items and compute line totals.
     * Throws if any product is not found, inactive, or has insufficient stock.
     */
    private List<CartLine> resolveCartLines(List<PosCartItemDto> items, Company company) {
        List<CartLine> lines = new ArrayList<>();
        for (PosCartItemDto cartItem : items) {
            if (cartItem.getQuantity() == null || cartItem.getQuantity() <= 0) {
                throw new RuntimeException("Quantity must be greater than zero for each item");
            }

            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new RuntimeException(
                            "Product not found: " + cartItem.getProductId()));

            if (!product.isActive()) {
                throw new RuntimeException("Product is inactive: " + product.getName());
            }

            // Check stock availability
            ProductStock stock = stockRepository
                    .findByProductIdAndCompanyId(product.getId(), company.getId())
                    .orElse(null);

            int available = stock != null ? stock.getQuantityOnHand() : 0;
            if (available < cartItem.getQuantity()) {
                throw new RuntimeException(
                    "Insufficient stock for \"" + product.getName() + "\". "
                    + "Available: " + available + ", Requested: " + cartItem.getQuantity());
            }

            BigDecimal unitPrice = product.getSalePrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            lines.add(new CartLine(product, cartItem.getQuantity(), unitPrice, lineTotal));
        }
        return lines;
    }

    /**
     * Reduce stock and record movement history for one product line.
     */
    private void reduceStock(Product product, Company company, int quantity,
                              BigDecimal unitPrice, PosSale sale,
                              String invoiceNumber, java.time.LocalDate date) {

        ProductStock stock = stockRepository
                .findByProductIdAndCompanyId(product.getId(), company.getId())
                .orElseThrow(() -> new RuntimeException(
                        "Stock record missing for product: " + product.getName()));

        stock.setQuantityOnHand(stock.getQuantityOnHand() - quantity);
        stockRepository.save(stock);

        InventoryMovement movement = new InventoryMovement();
        movement.setProduct(product);
        movement.setCompany(company);
        movement.setMovementType(MovementType.SALE);
        movement.setQuantity(-quantity);   // negative = stock out
        movement.setUnitCost(unitPrice);
        movement.setDate(date);
        movement.setReference(invoiceNumber);
        movement.setNote("POS sale — " + invoiceNumber);
        movement.setPosSale(sale);
        movementRepository.save(movement);
    }

    /**
     * Resolve the debit (payment) account.
     *   CASH   → Cash or Bank account (ASSET)
     *   CREDIT → Accounts Receivable (ASSET)
     */
    private Account resolvePaymentAccount(PosCheckoutRequest req, Company company) {
        // Explicit override
        if (req.getPaymentAccountId() != null) {
            return accountRepository.findById(req.getPaymentAccountId())
                    .orElseThrow(() -> new RuntimeException("Payment account not found"));
        }

        Long cid = company.getId();

        if (req.getPaymentMethod() == PaymentMethod.CASH) {
            return findAccountByKeyword(cid, "cash", Account.AccountType.ASSET)
                .or(() -> findAccountByKeyword(cid, "bank", Account.AccountType.ASSET))
                .orElseThrow(() -> new RuntimeException(
                    "No Cash/Bank account found. Please create one or pass paymentAccountId."));
        } else {
            // CREDIT
            return findAccountByKeyword(cid, "receivable", Account.AccountType.ASSET)
                .orElseThrow(() -> new RuntimeException(
                    "No Accounts Receivable account found. Please create one or pass paymentAccountId."));
        }
    }

    /**
     * Resolve the credit (revenue) account.
     *   Always → Sales Revenue (REVENUE)
     */
    private Account resolveRevenueAccount(PosCheckoutRequest req, Company company) {
        if (req.getRevenueAccountId() != null) {
            return accountRepository.findById(req.getRevenueAccountId())
                    .orElseThrow(() -> new RuntimeException("Revenue account not found"));
        }

        Long cid = company.getId();
        return findAccountByKeyword(cid, "sale", Account.AccountType.REVENUE)
            .or(() -> findAccountByKeyword(cid, "revenue", Account.AccountType.REVENUE))
            .orElseThrow(() -> new RuntimeException(
                "No Sales Revenue account found. Please create one or pass revenueAccountId."));
    }

    private java.util.Optional<Account> findAccountByKeyword(
            Long companyId, String keyword, Account.AccountType type) {
        return accountRepository.findByCompanyIdAndType(companyId, type)
                .stream()
                .filter(a -> a.getName().toLowerCase().contains(keyword.toLowerCase()))
                .findFirst();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DTO MAPPERS
    // ─────────────────────────────────────────────────────────────────────────

    private PosSaleResponse toDto(PosSale sale) {
        PosSaleResponse r = new PosSaleResponse();
        r.setId(sale.getId());
        r.setInvoiceNumber(sale.getInvoiceNumber());
        r.setDate(sale.getDate() != null ? sale.getDate().toString() : null);
        r.setPaymentMethod(sale.getPaymentMethod());
        r.setStatus(sale.getStatus());
        r.setSubtotal(sale.getSubtotal());
        r.setGrandTotal(sale.getGrandTotal());
        r.setNote(sale.getNote());

        if (sale.getCustomer() != null) {
            r.setCustomerId(sale.getCustomer().getId());
            r.setCustomerName(sale.getCustomer().getName());
        }

        if (sale.getCompany() != null) r.setCompanyId(sale.getCompany().getId());
        if (sale.getLinkedTransaction() != null)
            r.setLinkedTransactionId(sale.getLinkedTransaction().getId());

        if (sale.getItems() != null) {
            r.setItems(sale.getItems().stream().map(item -> {
                PosSaleItemResponse ir = new PosSaleItemResponse();
                ir.setId(item.getId());
                ir.setQuantity(item.getQuantity());
                ir.setUnitPrice(item.getUnitPrice());
                ir.setLineTotal(item.getLineTotal());
                if (item.getProduct() != null) {
                    ir.setProductId(item.getProduct().getId());
                    ir.setProductName(item.getProduct().getName());
                    ir.setProductUnit(item.getProduct().getUnit());
                }
                return ir;
            }).collect(Collectors.toList()));
        }

        return r;
    }

    private ProductStockResponse toStockDto(ProductStock s) {
        ProductStockResponse r = new ProductStockResponse();
        r.setQuantityOnHand(s.getQuantityOnHand());
        r.setAverageCost(s.getAverageCost());
        if (s.getProduct() != null) {
            r.setProductId(s.getProduct().getId());
            r.setProductName(s.getProduct().getName());
            r.setProductUnit(s.getProduct().getUnit());
            r.setSalePrice(s.getProduct().getSalePrice());
        }
        if (s.getCompany() != null) r.setCompanyId(s.getCompany().getId());
        return r;
    }

    private InventoryMovementResponse toMovementDto(InventoryMovement m) {
        InventoryMovementResponse r = new InventoryMovementResponse();
        r.setId(m.getId());
        r.setMovementType(m.getMovementType());
        r.setQuantity(m.getQuantity());
        r.setUnitCost(m.getUnitCost());
        r.setDate(m.getDate() != null ? m.getDate().toString() : null);
        r.setReference(m.getReference());
        r.setNote(m.getNote());
        if (m.getProduct() != null) {
            r.setProductId(m.getProduct().getId());
            r.setProductName(m.getProduct().getName());
        }
        if (m.getCompany() != null) r.setCompanyId(m.getCompany().getId());
        return r;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // INNER HELPER
    // ─────────────────────────────────────────────────────────────────────────

    private static class CartLine {
        final Product product;
        final int quantity;
        final BigDecimal unitPrice;
        final BigDecimal lineTotal;

        CartLine(Product product, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
            this.product   = product;
            this.quantity  = quantity;
            this.unitPrice = unitPrice;
            this.lineTotal = lineTotal;
        }

        BigDecimal getLineTotal() { return lineTotal; }
    }
}