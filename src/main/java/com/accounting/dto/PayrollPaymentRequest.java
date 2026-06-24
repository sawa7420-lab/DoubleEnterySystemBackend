package com.accounting.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public class PayrollPaymentRequest {

    @NotNull(message = "Payroll ID is required")
    private Long payrollId;

    // If null → pay ALL employees in this payroll
    private List<Long> employeeIds;

    @NotNull(message = "Payment account ID is required")
    private Long paymentAccountId;

    @NotNull(message = "Payment date is required")
    private LocalDate paymentDate;

    private String notes;

    public Long getPayrollId() { return payrollId; }
    public void setPayrollId(Long payrollId) { this.payrollId = payrollId; }

    public List<Long> getEmployeeIds() { return employeeIds; }
    public void setEmployeeIds(List<Long> employeeIds) { this.employeeIds = employeeIds; }

    public Long getPaymentAccountId() { return paymentAccountId; }
    public void setPaymentAccountId(Long paymentAccountId) { this.paymentAccountId = paymentAccountId; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}