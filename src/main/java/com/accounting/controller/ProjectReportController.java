package com.accounting.controller;

import com.accounting.dto.LedgerEntryDto;
import com.accounting.dto.ProjectReportDto;
import com.accounting.service.ProjectReportService;
import com.accounting.service.ProjectSalaryAllocationService;
import com.accounting.model.ProjectSalaryAllocation;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/project-reports")
public class ProjectReportController {

    private final ProjectReportService reportService;
    private final ProjectSalaryAllocationService allocationService;

    public ProjectReportController(ProjectReportService reportService,
                                   ProjectSalaryAllocationService allocationService) {
        this.reportService = reportService;
        this.allocationService = allocationService;
    }

    /** 1. Project Dashboard */
    @GetMapping("/{projectId}/dashboard")
    public ResponseEntity<ProjectReportDto.ProjectDashboard> getDashboard(
            @PathVariable Long projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(reportService.getDashboard(projectId, fromDate, toDate));
    }

    /** 2. Project Profit & Loss */
    @GetMapping("/{projectId}/profit-loss")
    public ResponseEntity<ProjectReportDto.ProjectProfitLoss> getProfitLoss(
            @PathVariable Long projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(reportService.getProfitLoss(projectId, fromDate, toDate));
    }

    /** 3. Project Cash Flow */
    @GetMapping("/{projectId}/cash-flow")
    public ResponseEntity<ProjectReportDto.ProjectCashFlow> getCashFlow(
            @PathVariable Long projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(reportService.getCashFlow(projectId, fromDate, toDate));
    }

    /** 4. Budget vs Actual */
    @GetMapping("/{projectId}/budget-vs-actual")
    public ResponseEntity<ProjectReportDto.BudgetVsActual> getBudgetVsActual(
            @PathVariable Long projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(reportService.getBudgetVsActual(projectId, fromDate, toDate));
    }

    /** 5. Project Revenue Report */
    @GetMapping("/{projectId}/revenue")
    public ResponseEntity<List<ProjectReportDto.LineItem>> getRevenueReport(
            @PathVariable Long projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(reportService.getRevenueReport(projectId, fromDate, toDate));
    }

    /** 6. Project Expense Report */
    @GetMapping("/{projectId}/expenses")
    public ResponseEntity<List<ProjectReportDto.LineItem>> getExpenseReport(
            @PathVariable Long projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(reportService.getExpenseReport(projectId, fromDate, toDate));
    }

    /** 7. Project Staff Cost Report */
    @GetMapping("/{projectId}/staff-cost")
    public ResponseEntity<ProjectReportDto.ProjectStaffCostReport> getStaffCostReport(
            @PathVariable Long projectId) {
        return ResponseEntity.ok(reportService.getStaffCostReport(projectId));
    }

    /** 8. Project Trial Balance */
    @GetMapping("/{projectId}/trial-balance")
    public ResponseEntity<List<ProjectReportDto.TrialBalanceLine>> getTrialBalance(
            @PathVariable Long projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(reportService.getTrialBalance(projectId, fromDate, toDate));
    }

    /** 9. Project Ledger */
    @GetMapping("/{projectId}/ledger")
    public ResponseEntity<List<LedgerEntryDto>> getProjectLedger(
            @PathVariable Long projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(reportService.getProjectLedger(projectId, fromDate, toDate));
    }

    /** 10. Project Balance Sheet */
    @GetMapping("/{projectId}/balance-sheet")
    public ResponseEntity<Map<String, Object>> getBalanceSheet(
            @PathVariable Long projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(reportService.getProjectBalanceSheet(projectId, fromDate, toDate));
    }

    /** 11. Project Profitability Report (all projects in a company) */
    @GetMapping("/company/{companyId}/profitability")
    public ResponseEntity<Map<String, Object>> getProfitability(@PathVariable Long companyId) {
        return ResponseEntity.ok(reportService.getProfitability(companyId));
    }

    /** Salary allocations for a project */
    @GetMapping("/{projectId}/salary-allocations")
    public ResponseEntity<List<ProjectSalaryAllocation>> getSalaryAllocations(
            @PathVariable Long projectId) {
        return ResponseEntity.ok(allocationService.getByProject(projectId));
    }
}