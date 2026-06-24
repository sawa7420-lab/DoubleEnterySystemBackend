package com.accounting.dto;

import java.math.BigDecimal;

public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal salePrice;
    private BigDecimal purchasePrice;
    private String unit;
    private boolean active;
    private Long companyId;
    private Long defaultSaleDebitAccountId;
    private String defaultSaleDebitAccountName;
    private Long defaultSaleCreditAccountId;
    private String defaultSaleCreditAccountName;
    private Long defaultPurchaseDebitAccountId;
    private String defaultPurchaseDebitAccountName;
    private Long defaultPurchaseCreditAccountId;
    private String defaultPurchaseCreditAccountName;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal p) { this.salePrice = p; }
    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(BigDecimal p) { this.purchasePrice = p; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public Long getDefaultSaleDebitAccountId() { return defaultSaleDebitAccountId; }
    public void setDefaultSaleDebitAccountId(Long id) { this.defaultSaleDebitAccountId = id; }
    public String getDefaultSaleDebitAccountName() { return defaultSaleDebitAccountName; }
    public void setDefaultSaleDebitAccountName(String n) { this.defaultSaleDebitAccountName = n; }
    public Long getDefaultSaleCreditAccountId() { return defaultSaleCreditAccountId; }
    public void setDefaultSaleCreditAccountId(Long id) { this.defaultSaleCreditAccountId = id; }
    public String getDefaultSaleCreditAccountName() { return defaultSaleCreditAccountName; }
    public void setDefaultSaleCreditAccountName(String n) { this.defaultSaleCreditAccountName = n; }
    public Long getDefaultPurchaseDebitAccountId() { return defaultPurchaseDebitAccountId; }
    public void setDefaultPurchaseDebitAccountId(Long id) { this.defaultPurchaseDebitAccountId = id; }
    public String getDefaultPurchaseDebitAccountName() { return defaultPurchaseDebitAccountName; }
    public void setDefaultPurchaseDebitAccountName(String n) { this.defaultPurchaseDebitAccountName = n; }
    public Long getDefaultPurchaseCreditAccountId() { return defaultPurchaseCreditAccountId; }
    public void setDefaultPurchaseCreditAccountId(Long id) { this.defaultPurchaseCreditAccountId = id; }
    public String getDefaultPurchaseCreditAccountName() { return defaultPurchaseCreditAccountName; }
    public void setDefaultPurchaseCreditAccountName(String n) { this.defaultPurchaseCreditAccountName = n; }
}