package com.accounting.service;

import com.accounting.dto.SPRequest;
import com.accounting.dto.SPResponse;
import com.accounting.model.*;
import com.accounting.model.SalesPurchaseTransaction.TransactionType;
import com.accounting.model.SalesPurchaseTransaction.PaymentStatus;
import com.accounting.repository.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SalesPurchaseService {

    private final SalesPurchaseRepository spRepository;
    private final ProductRepository productRepository;
    private final AccountRepository accountRepository;
    private final CompanyRepository companyRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionEntryRepository entryRepository;
    private final UserRepository userRepository;
    private final PartyRepository partyRepository;

    public SalesPurchaseService(
            SalesPurchaseRepository spRepository,
            ProductRepository productRepository,
            AccountRepository accountRepository,
            CompanyRepository companyRepository,
            TransactionRepository transactionRepository,
            TransactionEntryRepository entryRepository,
            UserRepository userRepository,
            PartyRepository partyRepository) {
        this.spRepository        = spRepository;
        this.productRepository   = productRepository;
        this.accountRepository   = accountRepository;
        this.companyRepository   = companyRepository;
        this.transactionRepository = transactionRepository;
        this.entryRepository     = entryRepository;
        this.userRepository      = userRepository;
        this.partyRepository     = partyRepository;
    }

    public List<SPResponse> getByCompany(Long companyId) {
        return spRepository.findByCompanyIdOrderByDateDesc(companyId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<SPResponse> getByType(Long companyId, String type) {
        TransactionType tt = TransactionType.valueOf(type.toUpperCase());
        return spRepository.findByCompanyIdAndTransactionTypeOrderByDateDesc(companyId, tt)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public SPResponse create(SPRequest req) {

        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        int quantity = req.getQuantity() != null ? req.getQuantity() : 1;
        if (quantity <= 0)
            throw new RuntimeException("Quantity must be greater than zero");

        // ── Resolve product & amount ──────────────────────────────────────────
        Product product = null;
        BigDecimal amount;

        if (req.getProductId() != null) {
            product = productRepository.findById(req.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            amount = (req.getTransactionType() == TransactionType.SALE
                    ? product.getSalePrice()
                    : product.getPurchasePrice())
                    .multiply(BigDecimal.valueOf(quantity));

        } else {
            if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0)
                throw new IllegalArgumentException("Amount must be greater than zero");

            amount = req.getAmount();
        }

        // ── Resolve DR / CR accounts ──────────────────────────────────────────
        Account debitAccount  = resolveDebitAccount(req, product, company);
        Account creditAccount = resolveCreditAccount(req, product, company);

        if (debitAccount == null || creditAccount == null) {
            throw new IllegalArgumentException(
                    "Could not resolve accounts. Set default accounts on the product or select manually.");
        }

        // ── Validate & resolve party ──────────────────────────────────────────
        Party party = null;

        if (req.getPartyId() != null) {
            party = partyRepository.findById(req.getPartyId())
                    .orElseThrow(() -> new RuntimeException("Party not found"));

            if (req.getTransactionType() == TransactionType.SALE
                    && party.getType() == PartyType.VENDOR) {
                throw new RuntimeException("A VENDOR party cannot be used in a SALE transaction");
            }

            if (req.getTransactionType() == TransactionType.PURCHASE
                    && party.getType() == PartyType.CUSTOMER) {
                throw new RuntimeException("A CUSTOMER party cannot be used in a PURCHASE transaction");
            }
        }

        // ── Invoice number & description ──────────────────────────────────────
        String invoiceNum = req.getInvoiceNumber();

        if (invoiceNum == null || invoiceNum.isBlank()) {
            String prefix = req.getTransactionType() == TransactionType.SALE
                    ? "INV"
                    : "PO";

            invoiceNum = prefix + "-" + System.currentTimeMillis();
        }

        String desc = req.getDescription();

        if (desc == null || desc.isBlank()) {

            String action = req.getTransactionType() == TransactionType.SALE
                    ? "Sale"
                    : "Purchase";

            String pName = product != null
                    ? product.getName()
                    : "Manual";

            String partyPart = party != null
                    ? " — " + party.getName()
                    : "";

            String statusPart = req.getPaymentStatus() == PaymentStatus.INVOICE
                    ? " (Invoice — Payment Pending)"
                    : " (Paid)";

            desc = action + " of " + pName + partyPart + statusPart;
        }

        // ── Current user ──────────────────────────────────────────────────────
        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByUsername(username).orElse(null);

        // ── Create journal transaction ────────────────────────────────────────
        Transaction tx = new Transaction();
        tx.setDate(req.getDate());
        tx.setDescription(desc);
        tx.setCompany(company);
        tx.setCreatedBy(user);
        tx.setEntries(new ArrayList<>());

        Transaction savedTx = transactionRepository.save(tx);

        TransactionEntry dr = new TransactionEntry();
        dr.setTransaction(savedTx);
        dr.setAccount(debitAccount);
        dr.setDebit(amount);
        dr.setCredit(BigDecimal.ZERO);
        dr.setDescription(desc);

        entryRepository.save(dr);

        TransactionEntry cr = new TransactionEntry();
        cr.setTransaction(savedTx);
        cr.setAccount(creditAccount);
        cr.setDebit(BigDecimal.ZERO);
        cr.setCredit(amount);
        cr.setDescription(desc);

        entryRepository.save(cr);

        // ── Save SP record ────────────────────────────────────────────────────
        SalesPurchaseTransaction sp = new SalesPurchaseTransaction();

        sp.setTransactionType(req.getTransactionType());
        sp.setPaymentStatus(req.getPaymentStatus());
        sp.setAmount(amount);
        sp.setQuantity(quantity);
        sp.setDate(req.getDate());
        sp.setInvoiceNumber(invoiceNum);
        sp.setDescription(desc);
        sp.setProduct(product);
        sp.setParty(party);
        sp.setDebitAccount(debitAccount);
        sp.setCreditAccount(creditAccount);
        sp.setCompany(company);
        sp.setLinkedTransaction(savedTx);

        return toDto(spRepository.save(sp));
    }

    @Transactional
    public SPResponse update(Long id, SPRequest req) {

        SalesPurchaseTransaction sp = spRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        Account debitAccount = accountRepository.findById(req.getDebitAccountId())
                .orElseThrow(() -> new RuntimeException("Debit account not found"));

        Account creditAccount = accountRepository.findById(req.getCreditAccountId())
                .orElseThrow(() -> new RuntimeException("Credit account not found"));

        BigDecimal amount = req.getAmount() != null
                ? req.getAmount()
                : sp.getAmount();

        String desc = req.getDescription() != null
                ? req.getDescription()
                : sp.getDescription();

        // Update party
        if (req.getPartyId() != null) {

            Party party = partyRepository.findById(req.getPartyId())
                    .orElseThrow(() -> new RuntimeException("Party not found"));

            sp.setParty(party);

        } else {
            sp.setParty(null);
        }

        // Update linked journal entries
        if (sp.getLinkedTransaction() != null) {

            Transaction tx = sp.getLinkedTransaction();

            tx.setDate(req.getDate());
            tx.setDescription(desc);

            entryRepository.deleteAll(tx.getEntries());
            tx.getEntries().clear();

            TransactionEntry drE = new TransactionEntry();
            drE.setTransaction(tx);
            drE.setAccount(debitAccount);
            drE.setDebit(amount);
            drE.setCredit(BigDecimal.ZERO);

            entryRepository.save(drE);

            TransactionEntry crE = new TransactionEntry();
            crE.setTransaction(tx);
            crE.setAccount(creditAccount);
            crE.setDebit(BigDecimal.ZERO);
            crE.setCredit(amount);

            entryRepository.save(crE);

            transactionRepository.save(tx);
        }

        sp.setTransactionType(req.getTransactionType());
        sp.setPaymentStatus(req.getPaymentStatus());
        sp.setAmount(amount);
        sp.setDate(req.getDate());
        sp.setDescription(desc);
        sp.setDebitAccount(debitAccount);
        sp.setCreditAccount(creditAccount);

        if (req.getInvoiceNumber() != null && !req.getInvoiceNumber().isBlank()) {
            sp.setInvoiceNumber(req.getInvoiceNumber());
        }

        return toDto(spRepository.save(sp));
    }

    @Transactional
    public void delete(Long id) {

        SalesPurchaseTransaction sp = spRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (sp.getLinkedTransaction() != null) {
            transactionRepository.deleteById(sp.getLinkedTransaction().getId());
        }

        spRepository.deleteById(id);
    }

    @Transactional
    public SPResponse markAsPaid(Long id, Long paymentAccountId) {

        SalesPurchaseTransaction sp = spRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + id));

        // Allow re-marking if somehow called again — just update silently
        if (sp.getPaymentStatus() == PaymentStatus.PAID) {
            return toDto(sp);
        }

        sp.setPaymentStatus(PaymentStatus.PAID);

        // Create a separate balanced payment transaction
        if (paymentAccountId != null) {

            Account payAcc = accountRepository.findById(paymentAccountId)
                    .orElse(null);

            if (payAcc != null) {

                boolean isSale = sp.getTransactionType() == TransactionType.SALE;

                // Get the original invoice's debit/credit accounts so we can
                // reverse the receivable/payable leg of the invoice entry.
                //
                // SALE invoice was:   DR Accounts Receivable / CR Sales Revenue
                // Payment entry is:   DR Cash/Bank            / CR Accounts Receivable
                //
                // PURCHASE invoice:   DR Inventory/Purchases  / CR Accounts Payable
                // Payment entry is:   DR Accounts Payable     / CR Cash/Bank
                //
                // The account to "settle" is the receivable (for sales) or
                // payable (for purchases) that was used on the invoice.

                Account settleAccount = isSale
                        ? sp.getDebitAccount()   // Accounts Receivable (was DR on invoice)
                        : sp.getCreditAccount();  // Accounts Payable    (was CR on invoice)

                String payDesc = (isSale ? "Payment received for " : "Payment made for ")
                        + sp.getInvoiceNumber();

                // Create a brand-new balanced payment transaction
                Transaction payTx = new Transaction();
                payTx.setDate(java.time.LocalDate.now());
                payTx.setDescription(payDesc);
                payTx.setCompany(sp.getCompany());
                payTx.setEntries(new ArrayList<>());

                Transaction savedPayTx = transactionRepository.save(payTx);

                if (isSale) {
                    // DR Cash/Bank (payment account)
                    TransactionEntry drEntry = new TransactionEntry();
                    drEntry.setTransaction(savedPayTx);
                    drEntry.setAccount(payAcc);
                    drEntry.setDebit(sp.getAmount());
                    drEntry.setCredit(BigDecimal.ZERO);
                    drEntry.setDescription(payDesc);
                    entryRepository.save(drEntry);

                    // CR Accounts Receivable (settle the invoice)
                    TransactionEntry crEntry = new TransactionEntry();
                    crEntry.setTransaction(savedPayTx);
                    crEntry.setAccount(settleAccount);
                    crEntry.setDebit(BigDecimal.ZERO);
                    crEntry.setCredit(sp.getAmount());
                    crEntry.setDescription(payDesc);
                    entryRepository.save(crEntry);

                } else {
                    // DR Accounts Payable (settle the invoice)
                    TransactionEntry drEntry = new TransactionEntry();
                    drEntry.setTransaction(savedPayTx);
                    drEntry.setAccount(settleAccount);
                    drEntry.setDebit(sp.getAmount());
                    drEntry.setCredit(BigDecimal.ZERO);
                    drEntry.setDescription(payDesc);
                    entryRepository.save(drEntry);

                    // CR Cash/Bank (payment account)
                    TransactionEntry crEntry = new TransactionEntry();
                    crEntry.setTransaction(savedPayTx);
                    crEntry.setAccount(payAcc);
                    crEntry.setDebit(BigDecimal.ZERO);
                    crEntry.setCredit(sp.getAmount());
                    crEntry.setDescription(payDesc);
                    entryRepository.save(crEntry);
                }
            }
        }

        return toDto(spRepository.save(sp));
    }

    // ── Account resolution ────────────────────────────────────────────────────

    /**
     * Auto DR/CR rules:
     *
     * SALE — INVOICE:
     * DR: Accounts Receivable
     * CR: Sales Revenue
     *
     * SALE — PAID:
     * DR: Cash/Bank
     * CR: Sales Revenue
     *
     * PURCHASE — INVOICE:
     * DR: Inventory/Purchases
     * CR: Accounts Payable
     *
     * PURCHASE — PAID:
     * DR: Inventory/Purchases
     * CR: Cash/Bank
     */
    private Account resolveDebitAccount(
            SPRequest req,
            Product product,
            Company company) {

        // 1. Explicit override
        if (req.getDebitAccountId() != null) {
            return accountRepository.findById(req.getDebitAccountId())
                    .orElse(null);
        }

        // 2. Product default
        if (product != null) {

            Account def = req.getTransactionType() == TransactionType.SALE
                    ? product.getDefaultSaleDebitAccount()
                    : product.getDefaultPurchaseDebitAccount();

            if (def != null)
                return def;
        }

        // 3. Auto resolve
        Long cid = company.getId();

        if (req.getTransactionType() == TransactionType.SALE) {

            if (req.getPaymentStatus() == PaymentStatus.INVOICE) {

                return findAccountByNameContaining(
                        cid,
                        "receivable",
                        Account.AccountType.ASSET
                ).orElseGet(() ->
                        firstByType(cid, Account.AccountType.ASSET));

            } else {

                return findAccountByNameContaining(
                        cid,
                        "cash",
                        Account.AccountType.ASSET
                ).or(() ->
                        findAccountByNameContaining(
                                cid,
                                "bank",
                                Account.AccountType.ASSET))
                        .orElseGet(() ->
                                firstByType(cid, Account.AccountType.ASSET));
            }

        } else {

            return findAccountByNameContaining(
                    cid,
                    "inventor",
                    Account.AccountType.ASSET
            ).or(() ->
                    findAccountByNameContaining(
                            cid,
                            "purchas",
                            Account.AccountType.EXPENSE))
                    .orElseGet(() ->
                            firstByType(cid, Account.AccountType.EXPENSE));
        }
    }

    private Account resolveCreditAccount(
            SPRequest req,
            Product product,
            Company company) {

        // 1. Explicit override
        if (req.getCreditAccountId() != null) {
            return accountRepository.findById(req.getCreditAccountId())
                    .orElse(null);
        }

        // 2. Product default
        if (product != null) {

            Account def = req.getTransactionType() == TransactionType.SALE
                    ? product.getDefaultSaleCreditAccount()
                    : product.getDefaultPurchaseCreditAccount();

            if (def != null)
                return def;
        }

        // 3. Auto resolve
        Long cid = company.getId();

        if (req.getTransactionType() == TransactionType.SALE) {

            return findAccountByNameContaining(
                    cid,
                    "sale",
                    Account.AccountType.REVENUE
            ).or(() ->
                    findAccountByNameContaining(
                            cid,
                            "revenue",
                            Account.AccountType.REVENUE))
                    .orElseGet(() ->
                            firstByType(cid, Account.AccountType.REVENUE));

        } else {

            if (req.getPaymentStatus() == PaymentStatus.INVOICE) {

                return findAccountByNameContaining(
                        cid,
                        "payable",
                        Account.AccountType.LIABILITY
                ).orElseGet(() ->
                        firstByType(cid, Account.AccountType.LIABILITY));

            } else {

                return findAccountByNameContaining(
                        cid,
                        "cash",
                        Account.AccountType.ASSET
                ).or(() ->
                        findAccountByNameContaining(
                                cid,
                                "bank",
                                Account.AccountType.ASSET))
                        .orElseGet(() ->
                                firstByType(cid, Account.AccountType.ASSET));
            }
        }
    }

    private java.util.Optional<Account> findAccountByNameContaining(
            Long companyId,
            String keyword,
            Account.AccountType type) {

        return accountRepository.findByCompanyIdAndType(companyId, type)
                .stream()
                .filter(a -> a.getName()
                        .toLowerCase()
                        .contains(keyword.toLowerCase()))
                .findFirst();
    }

    private Account firstByType(
            Long companyId,
            Account.AccountType type) {

        return accountRepository.findByCompanyIdAndType(companyId, type)
                .stream()
                .findFirst()
                .orElse(null);
    }

    // ── DTO mapper ────────────────────────────────────────────────────────────
    private SPResponse toDto(SalesPurchaseTransaction sp) {

        SPResponse r = new SPResponse();

        r.setId(sp.getId());
        r.setTransactionType(sp.getTransactionType());
        r.setPaymentStatus(sp.getPaymentStatus());
        r.setAmount(sp.getAmount());
        r.setQuantity(sp.getQuantity());

        r.setDate(sp.getDate() != null
                ? sp.getDate().toString()
                : null);

        r.setInvoiceNumber(sp.getInvoiceNumber());
        r.setDescription(sp.getDescription());

        if (sp.getProduct() != null) {
            r.setProductId(sp.getProduct().getId());
            r.setProductName(sp.getProduct().getName());
        }

        if (sp.getParty() != null) {
            r.setPartyId(sp.getParty().getId());
            r.setPartyName(sp.getParty().getName());
            r.setPartyType(sp.getParty().getType().name());
        }

        if (sp.getDebitAccount() != null) {
            r.setDebitAccountId(sp.getDebitAccount().getId());
            r.setDebitAccountName(sp.getDebitAccount().getName());
        }

        if (sp.getCreditAccount() != null) {
            r.setCreditAccountId(sp.getCreditAccount().getId());
            r.setCreditAccountName(sp.getCreditAccount().getName());
        }

        if (sp.getCompany() != null) {
            r.setCompanyId(sp.getCompany().getId());
        }

        if (sp.getLinkedTransaction() != null) {
            r.setLinkedTransactionId(sp.getLinkedTransaction().getId());
        }

        return r;
    }
}