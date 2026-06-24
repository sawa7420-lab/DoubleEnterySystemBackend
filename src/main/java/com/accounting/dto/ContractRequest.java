package com.accounting.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ContractRequest {

    @NotNull(message = "Employee ID is required")
    private Long employeeId;

    @NotNull(message = "Basic salary is required")
    private BigDecimal basicSalary;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    private LocalDate endDate;

    private String status; // ACTIVE, EXPIRED, TERMINATED

    private String notes;

    private List<ContractAllowanceItem> allowances = new ArrayList<>();
    private List<ContractDeductionItem> deductions = new ArrayList<>();

    public static class ContractAllowanceItem {
        private Long allowanceTypeId;
        private BigDecimal amount;

        public Long getAllowanceTypeId() { return allowanceTypeId; }
        public void setAllowanceTypeId(Long allowanceTypeId) { this.allowanceTypeId = allowanceTypeId; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
    }

    public static class ContractDeductionItem {
        private Long deductionTypeId;
        private BigDecimal amount;

        public Long getDeductionTypeId() { return deductionTypeId; }
        public void setDeductionTypeId(Long deductionTypeId) { this.deductionTypeId = deductionTypeId; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
    }

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

    public BigDecimal getBasicSalary() { return basicSalary; }
    public void setBasicSalary(BigDecimal basicSalary) { this.basicSalary = basicSalary; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public List<ContractAllowanceItem> getAllowances() { return allowances; }
    public void setAllowances(List<ContractAllowanceItem> allowances) { this.allowances = allowances; }

    public List<ContractDeductionItem> getDeductions() { return deductions; }
    public void setDeductions(List<ContractDeductionItem> deductions) { this.deductions = deductions; }
}