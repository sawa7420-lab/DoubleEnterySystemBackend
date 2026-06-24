package com.accounting.dto;

import com.accounting.model.SalesPurchaseTransaction.PaymentStatus;
import com.accounting.model.SalesPurchaseTransaction.TransactionType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SPRequest {

    @NotNull
    private TransactionType transactionType;

    @NotNull
    private PaymentStatus paymentStatus;

    @NotNull
    private Long companyId;

    @NotNull
    private LocalDate date;

    // Optional — if provided, price & default accounts come from product
    private Long productId;

    // Optional — customer (for SALE) or vendor (for PURCHASE)
    private Long partyId;

    // Calculated from product × qty, or sent manually
    private BigDecimal amount;

    private Integer quantity = 1;

    private String invoiceNumber;

    private String description;

    // Optional — overrides product defaults when explicitly sent
    private Long debitAccountId;

    private Long creditAccountId;

    // Getters & setters
    public TransactionType getTransactionType()                        { return transactionType; }
    public void setTransactionType(TransactionType t)                  { this.transactionType = t; }

    public PaymentStatus getPaymentStatus()                            { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus p)                      { this.paymentStatus = p; }

    public Long getCompanyId()                                         { return companyId; }
    public void setCompanyId(Long companyId)                           { this.companyId = companyId; }

    public LocalDate getDate()                                         { return date; }
    public void setDate(LocalDate date)                                { this.date = date; }

    public Long getProductId()                                         { return productId; }
    public void setProductId(Long productId)                           { this.productId = productId; }

    public Long getPartyId()                                           { return partyId; }
    public void setPartyId(Long partyId)                               { this.partyId = partyId; }

    public BigDecimal getAmount()                                      { return amount; }
    public void setAmount(BigDecimal amount)                           { this.amount = amount; }

    public Integer getQuantity()                                       { return quantity; }
    public void setQuantity(Integer quantity)                          { this.quantity = quantity; }

    public String getInvoiceNumber()                                   { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber)                 { this.invoiceNumber = invoiceNumber; }

    public String getDescription()                                     { return description; }
    public void setDescription(String description)                     { this.description = description; }

    public Long getDebitAccountId()                                    { return debitAccountId; }
    public void setDebitAccountId(Long debitAccountId)                 { this.debitAccountId = debitAccountId; }

    public Long getCreditAccountId()                                   { return creditAccountId; }
    public void setCreditAccountId(Long creditAccountId)               { this.creditAccountId = creditAccountId; }
}