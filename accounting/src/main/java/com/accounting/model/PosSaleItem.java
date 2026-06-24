package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "pos_sale_items")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PosSaleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pos_sale_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "items"})
    private PosSale posSale;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnoreProperties({
            "hibernateLazyInitializer", "handler",
            "defaultSaleDebitAccount", "defaultSaleCreditAccount",
            "defaultPurchaseDebitAccount", "defaultPurchaseCreditAccount",
            "company", "vendor"
    })
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    // Unit price at time of sale (snapshot — price may change later)
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal unitPrice;

    // quantity × unitPrice
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal lineTotal;

    public PosSaleItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PosSale getPosSale() { return posSale; }
    public void setPosSale(PosSale posSale) { this.posSale = posSale; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public BigDecimal getLineTotal() { return lineTotal; }
    public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
}