package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "transaction_entries")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class TransactionEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "entries"})
    private Transaction transaction;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "account_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company"})
    private Account account;

    @Column(precision = 19, scale = 4)
    private BigDecimal debit;

    @Column(precision = 19, scale = 4)
    private BigDecimal credit;

    // ✅ Added description field
    private String description;

    public TransactionEntry() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Transaction getTransaction() { return transaction; }
    public void setTransaction(Transaction transaction) { this.transaction = transaction; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }

    public BigDecimal getDebit() { return debit; }
    public void setDebit(BigDecimal debit) { this.debit = debit; }

    public BigDecimal getCredit() { return credit; }
    public void setCredit(BigDecimal credit) { this.credit = credit; }

    // ✅ Added getter/setter
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Transaction transaction;
        private Account account;
        private BigDecimal debit;
        private BigDecimal credit;
        private String description;

        public Builder transaction(Transaction t) { this.transaction = t; return this; }
        public Builder account(Account a) { this.account = a; return this; }
        public Builder debit(BigDecimal d) { this.debit = d; return this; }
        public Builder credit(BigDecimal c) { this.credit = c; return this; }

        // ✅ Added builder method
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public TransactionEntry build() {
            TransactionEntry e = new TransactionEntry();
            e.transaction = this.transaction;
            e.account = this.account;
            e.debit = this.debit;
            e.credit = this.credit;
            e.description = this.description;
            return e;
        }
    }
}