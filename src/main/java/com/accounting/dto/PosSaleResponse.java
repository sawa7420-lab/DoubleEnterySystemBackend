package com.accounting.dto;

import com.accounting.model.PosSale.PaymentMethod;
import com.accounting.model.PosSale.SaleStatus;

import java.math.BigDecimal;
import java.util.List;

public class PosSaleResponse {

    private Long id;
    private String invoiceNumber;
    private String date;
    private PaymentMethod paymentMethod;
    private SaleStatus status;

    private BigDecimal subtotal;
    private BigDecimal grandTotal;

    private String note;

    // Customer (may be null for walk-ins)
    private Long customerId;
    private String customerName;

    private Long companyId;
    private Long linkedTransactionId;

    private List<PosSaleItemResponse> items;

    // ── getters / setters ──────────────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public SaleStatus getStatus() { return status; }
    public void setStatus(SaleStatus status) { this.status = status; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public BigDecimal getGrandTotal() { return grandTotal; }
    public void setGrandTotal(BigDecimal grandTotal) { this.grandTotal = grandTotal; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }

    public Long getLinkedTransactionId() { return linkedTransactionId; }
    public void setLinkedTransactionId(Long linkedTransactionId) { this.linkedTransactionId = linkedTransactionId; }

    public List<PosSaleItemResponse> getItems() { return items; }
    public void setItems(List<PosSaleItemResponse> items) { this.items = items; }

    // ── Nested line-item DTO ───────────────────────────────────────────────
    public static class PosSaleItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private String productUnit;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal lineTotal;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public String getProductUnit() { return productUnit; }
        public void setProductUnit(String productUnit) { this.productUnit = productUnit; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }

        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

        public BigDecimal getLineTotal() { return lineTotal; }
        public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
    }
}