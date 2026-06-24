package com.accounting.service;

import com.accounting.model.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Pure calculation logic — no DB writes here.
 * Salary = basic + allowances − deductions, with optional attendance pro-ration.
 */
@Service
public class PayrollCalculationService {

    private final AttendanceService attendanceService;

    public PayrollCalculationService(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    /**
     * Build a populated (but not yet persisted) PayrollDetail for one employee.
     */
    public PayrollDetail calculate(Payroll payroll, Employee employee,
                                   EmployeeContract contract, int month, int year) {

        PayrollDetail detail = new PayrollDetail();
        detail.setPayroll(payroll);
        detail.setEmployee(employee);
        detail.setContract(contract);

        BigDecimal basic = contract.getBasicSalary();
        detail.setBasicSalary(basic);

        // ── Allowances ────────────────────────────────────────────────────────
        BigDecimal totalAllowances = contract.getAllowances().stream()
                .map(EmployeeContractAllowance::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        detail.setTotalAllowances(totalAllowances);

        // ── Deductions ────────────────────────────────────────────────────────
        BigDecimal totalDeductions = contract.getDeductions().stream()
                .map(EmployeeContractDeduction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        detail.setTotalDeductions(totalDeductions);

        // ── Attendance ────────────────────────────────────────────────────────
        int workingDays = YearMonth.of(year, month).lengthOfMonth();
        detail.setWorkingDays(workingDays);

        int presentDays = attendanceService.countPresentDays(employee.getId(), month, year);
        detail.setPresentDays(presentDays);

        // Pro-rate if attendance data exists (presentDays > 0); otherwise pay full month
        BigDecimal grossSalary;
        if (presentDays > 0 && presentDays < workingDays) {
            BigDecimal fullGross = basic.add(totalAllowances);
            grossSalary = fullGross
                    .multiply(BigDecimal.valueOf(presentDays))
                    .divide(BigDecimal.valueOf(workingDays), 4, RoundingMode.HALF_UP);
        } else {
            grossSalary = basic.add(totalAllowances);
        }
        detail.setGrossSalary(grossSalary);

        BigDecimal netSalary = grossSalary.subtract(totalDeductions).max(BigDecimal.ZERO);
        detail.setNetSalary(netSalary);

        detail.setPaymentStatus(PaymentStatus.PENDING);
        return detail;
    }
}