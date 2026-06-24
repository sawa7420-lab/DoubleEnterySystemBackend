package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "payroll_payments")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PayrollPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "payroll_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "details", "company"})
    private Payroll payroll;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company", "department", "designation"})
    private Employee employee;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amountPaid;

    @Column(nullable = false)
    private LocalDate paymentDate;

    // The account from which salary is paid (e.g. Bank, Cash)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "payment_account_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company"})
    private Account paymentAccount;

    // Double-entry transaction created for this payment
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "linked_transaction_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Transaction linkedTransaction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.PAID;

    private String notes;

    public PayrollPayment() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Payroll getPayroll() { return payroll; }
    public void setPayroll(Payroll payroll) { this.payroll = payroll; }

    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }

    public Account getPaymentAccount() { return paymentAccount; }
    public void setPaymentAccount(Account paymentAccount) { this.paymentAccount = paymentAccount; }

    public Transaction getLinkedTransaction() { return linkedTransaction; }
    public void setLinkedTransaction(Transaction linkedTransaction) { this.linkedTransaction = linkedTransaction; }

    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}