package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "sales_purchase_transactions")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SalesPurchaseTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    private Integer quantity = 1;

    @Column(nullable = false)
    private LocalDate date;

    private String invoiceNumber;
    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id")
    @JsonIgnoreProperties({
            "hibernateLazyInitializer", "handler", "company",
            "defaultSaleDebitAccount", "defaultSaleCreditAccount",
            "defaultPurchaseDebitAccount", "defaultPurchaseCreditAccount"
    })
    private Product product;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "party_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Party party;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "debit_account_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company"})
    private Account debitAccount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "credit_account_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company"})
    private Account creditAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "owner"})
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "entries", "company", "createdBy"})
    private Transaction linkedTransaction;

    // ✅ Project Accounting: nullable project tag
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company", "costCenter", "manager"})
    private Project project;

    // ✅ Project Accounting: nullable cost center tag
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_center_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company"})
    private CostCenter costCenter;

    public enum TransactionType { SALE, PURCHASE }
    public enum PaymentStatus { INVOICE, PAID }

    public SalesPurchaseTransaction() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }

    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Party getParty() { return party; }
    public void setParty(Party party) { this.party = party; }

    public Account getDebitAccount() { return debitAccount; }
    public void setDebitAccount(Account debitAccount) { this.debitAccount = debitAccount; }

    public Account getCreditAccount() { return creditAccount; }
    public void setCreditAccount(Account creditAccount) { this.creditAccount = creditAccount; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    public Transaction getLinkedTransaction() { return linkedTransaction; }
    public void setLinkedTransaction(Transaction linkedTransaction) { this.linkedTransaction = linkedTransaction; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public CostCenter getCostCenter() { return costCenter; }
    public void setCostCenter(CostCenter costCenter) { this.costCenter = costCenter; }
}