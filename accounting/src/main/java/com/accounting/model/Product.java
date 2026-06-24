package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal salePrice;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal purchasePrice;

    private String unit;

    private boolean active = true;

    // Company that owns this product (for company-owned products)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "owner"})
    private Company company;

    // Vendor who listed this product (for vendor-listed products)
    // NULL means company-private product
    // NOT NULL means vendor listed — visible to all companies
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vendor_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password"})
    private User vendor;

    // Default accounts for auto double-entry
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "default_sale_debit_account_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company"})
    private Account defaultSaleDebitAccount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "default_sale_credit_account_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company"})
    private Account defaultSaleCreditAccount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "default_purchase_debit_account_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company"})
    private Account defaultPurchaseDebitAccount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "default_purchase_credit_account_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company"})
    private Account defaultPurchaseCreditAccount;

    public Product() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }
    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(BigDecimal purchasePrice) { this.purchasePrice = purchasePrice; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }
    public User getVendor() { return vendor; }
    public void setVendor(User vendor) { this.vendor = vendor; }
    public Account getDefaultSaleDebitAccount() { return defaultSaleDebitAccount; }
    public void setDefaultSaleDebitAccount(Account a) { this.defaultSaleDebitAccount = a; }
    public Account getDefaultSaleCreditAccount() { return defaultSaleCreditAccount; }
    public void setDefaultSaleCreditAccount(Account a) { this.defaultSaleCreditAccount = a; }
    public Account getDefaultPurchaseDebitAccount() { return defaultPurchaseDebitAccount; }
    public void setDefaultPurchaseDebitAccount(Account a) { this.defaultPurchaseDebitAccount = a; }
    public Account getDefaultPurchaseCreditAccount() { return defaultPurchaseCreditAccount; }
    public void setDefaultPurchaseCreditAccount(Account a) { this.defaultPurchaseCreditAccount = a; }
}
