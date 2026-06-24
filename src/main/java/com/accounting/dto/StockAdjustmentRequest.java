package com.accounting.dto;

import com.accounting.model.InventoryMovement.MovementType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class StockAdjustmentRequest {

    @NotNull
    private Long companyId;

    @NotNull
    private Long productId;

    @NotNull
    private MovementType movementType;  // OPENING, PURCHASE, RETURN, ADJUSTMENT

    @NotNull
    private Integer quantity;    // positive = stock in, negative = stock out

    private BigDecimal unitCost;

    @NotNull
    private LocalDate date;

    private String reference;

    private String note;

    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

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
}