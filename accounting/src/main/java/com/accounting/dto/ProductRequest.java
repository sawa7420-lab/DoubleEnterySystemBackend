package com.accounting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class ProductRequest {
    @NotBlank private String name;
    private String description;
    @NotNull private BigDecimal salePrice;
    @NotNull private BigDecimal purchasePrice;
    private String unit;
    @NotNull private Long companyId;
    private Long defaultSaleDebitAccountId;
    private Long defaultSaleCreditAccountId;
    private Long defaultPurchaseDebitAccountId;
    private Long defaultPurchaseCreditAccountId;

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
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public Long getDefaultSaleDebitAccountId() { return defaultSaleDebitAccountId; }
    public void setDefaultSaleDebitAccountId(Long id) { this.defaultSaleDebitAccountId = id; }
    public Long getDefaultSaleCreditAccountId() { return defaultSaleCreditAccountId; }
    public void setDefaultSaleCreditAccountId(Long id) { this.defaultSaleCreditAccountId = id; }
    public Long getDefaultPurchaseDebitAccountId() { return defaultPurchaseDebitAccountId; }
    public void setDefaultPurchaseDebitAccountId(Long id) { this.defaultPurchaseDebitAccountId = id; }
    public Long getDefaultPurchaseCreditAccountId() { return defaultPurchaseCreditAccountId; }
    public void setDefaultPurchaseCreditAccountId(Long id) { this.defaultPurchaseCreditAccountId = id; }
}