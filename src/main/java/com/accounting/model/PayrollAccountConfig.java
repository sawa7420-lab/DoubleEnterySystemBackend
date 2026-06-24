package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "payroll_account_config")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PayrollAccountConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false, unique = true)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Company company;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "salary_expense_account_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Account salaryExpenseAccount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "salary_payable_account_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Account salaryPayableAccount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "bank_cash_account_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Account bankCashAccount;

    public PayrollAccountConfig() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    public Account getSalaryExpenseAccount() { return salaryExpenseAccount; }
    public void setSalaryExpenseAccount(Account a) { this.salaryExpenseAccount = a; }

    public Account getSalaryPayableAccount() { return salaryPayableAccount; }
    public void setSalaryPayableAccount(Account a) { this.salaryPayableAccount = a; }

    public Account getBankCashAccount() { return bankCashAccount; }
    public void setBankCashAccount(Account a) { this.bankCashAccount = a; }
}