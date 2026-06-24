package com.accounting.service;

import com.accounting.model.*;
import com.accounting.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles project-wise salary allocation when a PayrollDetail is paid.
 * Called from PayrollPaymentService after each payment transaction is created.
 * Creates ProjectSalaryAllocation records AND tagged TransactionEntry records
 * so that project P&L / cash flow reports pick up salary as an expense.
 */
@Service
public class ProjectSalaryAllocationService {

    private final ProjectStaffRepository staffRepository;
    private final ProjectSalaryAllocationRepository allocationRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionEntryRepository entryRepository;
    private final AccountRepository accountRepository;

    public ProjectSalaryAllocationService(
            ProjectStaffRepository staffRepository,
            ProjectSalaryAllocationRepository allocationRepository,
            TransactionRepository transactionRepository,
            TransactionEntryRepository entryRepository,
            AccountRepository accountRepository) {
        this.staffRepository = staffRepository;
        this.allocationRepository = allocationRepository;
        this.transactionRepository = transactionRepository;
        this.entryRepository = entryRepository;
        this.accountRepository = accountRepository;
    }

    /**
     * For each active ProjectStaff record for this employee, create a
     * ProjectSalaryAllocation and a tagged TransactionEntry (DR Salary Expense
     * on the project) so that project expense reports are accurate.
     *
     * @param detail        The PayrollDetail that was just paid
     * @param salaryExpenseAccount The salary expense account used in the payroll payment
     * @param paymentDate   Date of payment
     */
    @Transactional
    public List<ProjectSalaryAllocation> allocateForPayrollDetail(
            PayrollDetail detail,
            Account salaryExpenseAccount,
            LocalDate paymentDate) {

        List<ProjectStaff> staffAssignments =
                staffRepository.findByEmployeeIdAndActiveTrue(detail.getEmployee().getId());

        if (staffAssignments.isEmpty()) {
            return List.of();
        }

        List<ProjectSalaryAllocation> allocations = new ArrayList<>();

        for (ProjectStaff ps : staffAssignments) {
            if (ps.getAllocationPercentage().compareTo(BigDecimal.ZERO) == 0) continue;

            BigDecimal allocatedAmount = detail.getNetSalary()
                    .multiply(ps.getAllocationPercentage())
                    .divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);

            // Create a project-tagged transaction entry (DR Salary Expense)
            // This makes the expense visible in project P&L
            Transaction parentTx = null;
            if (detail.getPayroll().getLinkedTransaction() != null) {
                parentTx = detail.getPayroll().getLinkedTransaction();
            }

            TransactionEntry taggedEntry = null;
            if (parentTx != null) {
                taggedEntry = TransactionEntry.builder()
                        .transaction(parentTx)
                        .account(salaryExpenseAccount)
                        .debit(allocatedAmount)
                        .credit(BigDecimal.ZERO)
                        .description("Salary allocation – " + detail.getEmployee().getFullName()
                                + " – " + ps.getAllocationPercentage() + "% → " + ps.getProject().getProjectCode())
                        .project(ps.getProject())
                        .costCenter(ps.getProject().getCostCenter())
                        .build();
                taggedEntry = entryRepository.save(taggedEntry);
            }

            ProjectSalaryAllocation allocation = new ProjectSalaryAllocation();
            allocation.setProject(ps.getProject());
            allocation.setEmployee(detail.getEmployee());
            allocation.setPayrollDetail(detail);
            allocation.setTransactionEntry(taggedEntry);
            allocation.setAllocationPercentage(ps.getAllocationPercentage());
            allocation.setAllocatedAmount(allocatedAmount);
            allocation.setAllocationDate(paymentDate);
            allocation.setPayPeriod(detail.getPayroll().getPayPeriod());

            allocations.add(allocationRepository.save(allocation));
        }

        return allocations;
    }

    public List<ProjectSalaryAllocation> getByProject(Long projectId) {
        return allocationRepository.findByProjectId(projectId);
    }

    public List<ProjectSalaryAllocation> getByEmployee(Long employeeId) {
        return allocationRepository.findByEmployeeId(employeeId);
    }
}