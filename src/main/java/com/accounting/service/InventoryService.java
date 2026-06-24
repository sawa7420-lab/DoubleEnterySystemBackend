package com.accounting.service;

import com.accounting.dto.InventoryMovementResponse;
import com.accounting.dto.ProductStockResponse;
import com.accounting.dto.StockAdjustmentRequest;
import com.accounting.model.*;
import com.accounting.model.InventoryMovement.MovementType;
import com.accounting.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

/**
 * InventoryService — manages stock levels and movement history independently
 * of POS sales (used for opening stock, purchase receipts, returns, and
 * manual adjustments).
 *
 * POS-triggered stock reductions are handled inside PosService to keep
 * everything in one atomic checkout transaction.
 */
@Service
public class InventoryService {

    private final ProductStockRepository     stockRepository;
    private final InventoryMovementRepository movementRepository;
    private final ProductRepository          productRepository;
    private final CompanyRepository          companyRepository;

    public InventoryService(
            ProductStockRepository     stockRepository,
            InventoryMovementRepository movementRepository,
            ProductRepository          productRepository,
            CompanyRepository          companyRepository) {

        this.stockRepository  = stockRepository;
        this.movementRepository = movementRepository;
        this.productRepository  = productRepository;
        this.companyRepository  = companyRepository;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ADJUST STOCK
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public InventoryMovementResponse adjustStock(StockAdjustmentRequest req) {

        // SALE type is reserved for POS checkout — block it here
        if (req.getMovementType() == MovementType.SALE) {
            throw new RuntimeException(
                "SALE movement type is managed automatically by POS checkout. " +
                "Use ADJUSTMENT, OPENING, PURCHASE, or RETURN.");
        }

        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (req.getQuantity() == null || req.getQuantity() == 0) {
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

        // Update weighted average cost on stock additions
        if (req.getQuantity() > 0 && req.getUnitCost() != null
                && req.getUnitCost().compareTo(BigDecimal.ZERO) > 0) {

            BigDecimal existingValue = stock.getAverageCost()
                    .multiply(BigDecimal.valueOf(stock.getQuantityOnHand()));
            BigDecimal addedValue = req.getUnitCost()
                    .multiply(BigDecimal.valueOf(req.getQuantity()));

            BigDecimal newAvg = existingValue.add(addedValue)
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

        return toDto(movementRepository.save(movement));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // QUERIES
    // ─────────────────────────────────────────────────────────────────────────

    public List<ProductStockResponse> getStockByCompany(Long companyId) {
        return stockRepository.findByCompanyId(companyId)
                .stream().map(this::toStockDto).collect(Collectors.toList());
    }

    public ProductStockResponse getStockByProduct(Long productId, Long companyId) {
        ProductStock stock = stockRepository
                .findByProductIdAndCompanyId(productId, companyId)
                .orElseGet(() -> {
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
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<InventoryMovementResponse> getMovementsByProduct(Long productId, Long companyId) {
        return movementRepository.findByProductIdAndCompanyIdOrderByDateDesc(productId, companyId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DTO MAPPERS
    // ─────────────────────────────────────────────────────────────────────────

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

    private InventoryMovementResponse toDto(InventoryMovement m) {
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
}