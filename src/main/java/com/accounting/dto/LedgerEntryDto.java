// package com.accounting.dto;

// import java.math.BigDecimal;
// import java.time.LocalDate;

// public class LedgerEntryDto {
//     private Long transactionId;
//     private LocalDate date;
//     private String description;
//     private BigDecimal debit;
//     private BigDecimal credit;
//     private BigDecimal balance;
//     // Payment status for SP-linked entries ("PAID", "INVOICE", or null for plain journal entries)
//     private String paymentStatus;

//     public Long getTransactionId() { return transactionId; }
//     public void setTransactionId(Long transactionId) { this.transactionId = transactionId; }

//     public LocalDate getDate() { return date; }
//     public void setDate(LocalDate date) { this.date = date; }

//     public String getDescription() { return description; }
//     public void setDescription(String description) { this.description = description; }

//     public BigDecimal getDebit() { return debit; }
//     public void setDebit(BigDecimal debit) { this.debit = debit; }

//     public BigDecimal getCredit() { return credit; }
//     public void setCredit(BigDecimal credit) { this.credit = credit; }

//     public BigDecimal getBalance() { return balance; }
//     public void setBalance(BigDecimal balance) { this.balance = balance; }

//     public String getPaymentStatus() { return paymentStatus; }
//     public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
// }
package com.accounting.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LedgerEntryDto {
    private Long transactionId;
    private LocalDate date;
    private String description;
    private BigDecimal debit;
    private BigDecimal credit;
    private BigDecimal balance;
    // Payment status for SP-linked entries ("PAID", "INVOICE", or null for plain journal entries)
    private String paymentStatus;
    // ✅ Added for project ledger — which account this line belongs to
    private String accountName;

    public Long getTransactionId() { return transactionId; }
    public void setTransactionId(Long transactionId) { this.transactionId = transactionId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getDebit() { return debit; }
    public void setDebit(BigDecimal debit) { this.debit = debit; }

    public BigDecimal getCredit() { return credit; }
    public void setCredit(BigDecimal credit) { this.credit = credit; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }
}