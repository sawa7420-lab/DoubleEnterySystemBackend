package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Records the salary amount allocated to a specific project for one employee
 * in one payroll run. Created automatically when payroll is paid if the
 * employee has active ProjectStaff records with allocations.
 */
@Entity
@Table(name = "project_salary_allocations")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ProjectSalaryAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "project_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company", "costCenter", "manager"})
    private Project project;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company", "department", "designation"})
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payroll_detail_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private PayrollDetail payrollDetail;

    // The journal entry line that was created for this allocation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_entry_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TransactionEntry transactionEntry;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal allocationPercentage;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal allocatedAmount;

    @Column(nullable = false)
    private LocalDate allocationDate;

    private String payPeriod;

    public ProjectSalaryAllocation() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    public PayrollDetail getPayrollDetail() { return payrollDetail; }
    public void setPayrollDetail(PayrollDetail payrollDetail) { this.payrollDetail = payrollDetail; }

    public TransactionEntry getTransactionEntry() { return transactionEntry; }
    public void setTransactionEntry(TransactionEntry transactionEntry) { this.transactionEntry = transactionEntry; }

    public BigDecimal getAllocationPercentage() { return allocationPercentage; }
    public void setAllocationPercentage(BigDecimal allocationPercentage) { this.allocationPercentage = allocationPercentage; }

    public BigDecimal getAllocatedAmount() { return allocatedAmount; }
    public void setAllocatedAmount(BigDecimal allocatedAmount) { this.allocatedAmount = allocatedAmount; }

    public LocalDate getAllocationDate() { return allocationDate; }
    public void setAllocationDate(LocalDate allocationDate) { this.allocationDate = allocationDate; }

    public String getPayPeriod() { return payPeriod; }
    public void setPayPeriod(String payPeriod) { this.payPeriod = payPeriod; }
}