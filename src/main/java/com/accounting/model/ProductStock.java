package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "product_stock",
       uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "company_id"}))
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ProductStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnoreProperties({
            "hibernateLazyInitializer", "handler",
            "defaultSaleDebitAccount", "defaultSaleCreditAccount",
            "defaultPurchaseDebitAccount", "defaultPurchaseCreditAccount",
            "company", "vendor"
    })
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Company company;

    @Column(nullable = false)
    private Integer quantityOnHand = 0;

    // Average cost (for COGS calculation)
    @Column(precision = 19, scale = 4)
    private BigDecimal averageCost = BigDecimal.ZERO;

    public ProductStock() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    public Integer getQuantityOnHand() { return quantityOnHand; }
    public void setQuantityOnHand(Integer quantityOnHand) { this.quantityOnHand = quantityOnHand; }

    public BigDecimal getAverageCost() { return averageCost; }
    public void setAverageCost(BigDecimal averageCost) { this.averageCost = averageCost; }
}