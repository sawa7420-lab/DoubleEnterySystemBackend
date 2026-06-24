package com.accounting.dto;

import com.accounting.model.PosSale.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

// ─────────────────────────────────────────────────────────────────────────────
// REQUEST  — sent from frontend to checkout
// ─────────────────────────────────────────────────────────────────────────────
public class PosCheckoutRequest {

    @NotNull
    private Long companyId;

    @NotNull
    private LocalDate date;

    @NotNull
    private PaymentMethod paymentMethod;

    // Optional — walk-in sale needs no customer
    private Long customerId;

    // Account to debit for the sale:
    //   CASH  → cash/bank account
    //   CREDIT → accounts receivable account
    // If null, service auto-resolves using account naming convention
    private Long paymentAccountId;

    // Revenue account to credit. If null, auto-resolved.
    private Long revenueAccountId;

    private String note;

    @NotNull
    @Size(min = 1, message = "Cart must have at least one item")
    private List<PosCartItemDto> items;

    // ── getters / setters ──────────────────────────────────────────────────
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Long getPaymentAccountId() { return paymentAccountId; }
    public void setPaymentAccountId(Long paymentAccountId) { this.paymentAccountId = paymentAccountId; }

    public Long getRevenueAccountId() { return revenueAccountId; }
    public void setRevenueAccountId(Long revenueAccountId) { this.revenueAccountId = revenueAccountId; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public List<PosCartItemDto> getItems() { return items; }
    public void setItems(List<PosCartItemDto> items) { this.items = items; }
}