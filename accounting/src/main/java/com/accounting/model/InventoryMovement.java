package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "inventory_movements")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class InventoryMovement {

    public enum MovementType {
        OPENING,     // initial stock setup
        SALE,        // stock reduced via POS / sales transaction
        PURCHASE,    // stock increased via purchase
        RETURN,      // stock returned
        ADJUSTMENT   // manual adjustment
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnoreProperties({
            "hibernateLazyInitializer", "handler",
            "defaultSaleDebitAccount", "defaultSaleCreditAccount",
            "defaultPurchaseDebitAccount", "defaultPurchaseCreditAccount"
    })
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MovementType movementType;

    @Column(nullable = false)
    private Integer quantity;

    // Unit cost at the time of movement
    @Column(precision = 19, scale = 4)
    private BigDecimal unitCost;

    @Column(nullable = false)
    private LocalDate date;

    private String reference;   // invoice number, PO number, etc.

    private String note;

    // Optional link back to the POS sale
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pos_sale_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "items"})
    private PosSale posSale;

    public InventoryMovement() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    public MovementType getMovementType() { return movementType; }
    public void setMovementType(MovementType movementType) { this.movementType = movementType; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public PosSale getPosSale() { return posSale; }
    public void setPosSale(PosSale posSale) { this.posSale = posSale; }
}