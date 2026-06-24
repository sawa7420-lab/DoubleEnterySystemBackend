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

    private String description;

    // ✅ Project Accounting: line-level project tag (nullable)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company", "costCenter", "manager"})
    private Project project;

    // ✅ Project Accounting: line-level cost center tag (nullable)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_center_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company"})
    private CostCenter costCenter;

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

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public CostCenter getCostCenter() { return costCenter; }
    public void setCostCenter(CostCenter costCenter) { this.costCenter = costCenter; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Transaction transaction;
        private Account account;
        private BigDecimal debit;
        private BigDecimal credit;
        private String description;
        private Project project;
        private CostCenter costCenter;

        public Builder transaction(Transaction t) { this.transaction = t; return this; }
        public Builder account(Account a) { this.account = a; return this; }
        public Builder debit(BigDecimal d) { this.debit = d; return this; }
        public Builder credit(BigDecimal c) { this.credit = c; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder project(Project project) { this.project = project; return this; }
        public Builder costCenter(CostCenter costCenter) { this.costCenter = costCenter; return this; }

        public TransactionEntry build() {
            TransactionEntry e = new TransactionEntry();
            e.transaction = this.transaction;
            e.account = this.account;
            e.debit = this.debit;
            e.credit = this.credit;
            e.description = this.description;
            e.project = this.project;
            e.costCenter = this.costCenter;
            return e;
        }
    }
}