package com.accounting.service;

import com.accounting.dto.ProjectReportDto;
import com.accounting.dto.LedgerEntryDto;
import com.accounting.model.*;
import com.accounting.model.Account.AccountType;
import com.accounting.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core analytics service for project accounting reports.
 * All calculations reuse existing TransactionEntry data tagged with projectId —
 * no duplicate accounting logic.
 */
@Service
public class ProjectReportService {

    private final ProjectRepository projectRepository;
    private final TransactionEntryRepository entryRepository;
    private final ProjectStaffRepository staffRepository;
    private final ProjectSalaryAllocationRepository salaryAllocationRepository;
    private final SalesPurchaseRepository salesPurchaseRepository;

    public ProjectReportService(ProjectRepository projectRepository,
                                TransactionEntryRepository entryRepository,
                                ProjectStaffRepository staffRepository,
                                ProjectSalaryAllocationRepository salaryAllocationRepository,
                                SalesPurchaseRepository salesPurchaseRepository) {
        this.projectRepository = projectRepository;
        this.entryRepository = entryRepository;
        this.staffRepository = staffRepository;
        this.salaryAllocationRepository = salaryAllocationRepository;
        this.salesPurchaseRepository = salesPurchaseRepository;
    }

    // ─── Dashboard ────────────────────────────────────────────────────────────

    public ProjectReportDto.ProjectDashboard getDashboard(Long projectId,
                                                           LocalDate fromDate,
                                                           LocalDate toDate) {
        Project project = getProject(projectId);
        LocalDate from = fromDate != null ? fromDate : LocalDate.of(2000, 1, 1);
        LocalDate to   = toDate   != null ? toDate   : LocalDate.now();

        BigDecimal totalRevenue  = sumByAccountType(projectId, AccountType.REVENUE, from, to);
        BigDecimal totalExpenses = sumByAccountType(projectId, AccountType.EXPENSE, from, to);
        BigDecimal netProfitLoss = totalRevenue.subtract(totalExpenses);
        BigDecimal budget        = project.getBudget() != null ? project.getBudget() : BigDecimal.ZERO;
        BigDecimal savings       = budget.subtract(totalExpenses);
        BigDecimal netCashFlow   = computeNetCashFlow(projectId, from, to);
        int staffCount           = staffRepository.findByProjectIdAndActiveTrue(projectId).size();

        ProjectReportDto.ProjectDashboard dash = new ProjectReportDto.ProjectDashboard();
        dash.setProjectId(project.getId());
        dash.setProjectCode(project.getProjectCode());
        dash.setProjectName(project.getProjectName());
        dash.setClientName(project.getClientName());
        dash.setStatus(project.getStatus().name());
        dash.setBudget(budget);
        dash.setTotalRevenue(totalRevenue);
        dash.setTotalExpenses(totalExpenses);
        dash.setNetProfitLoss(netProfitLoss);
        dash.setSavings(savings);
        dash.setNetCashFlow(netCashFlow);
        dash.setStaffCount(staffCount);
        return dash;
    }

    // ─── Profit & Loss ────────────────────────────────────────────────────────

    public ProjectReportDto.ProjectProfitLoss getProfitLoss(Long projectId,
                                                             LocalDate fromDate,
                                                             LocalDate toDate) {
        Project project = getProject(projectId);
        LocalDate from = fromDate != null ? fromDate : LocalDate.of(2000, 1, 1);
        LocalDate to   = toDate   != null ? toDate   : LocalDate.now();

        List<TransactionEntry> revenueEntries =
                entryRepository.findByProjectIdAndAccountTypeAndDateRange(projectId, AccountType.REVENUE, from, to);
        List<TransactionEntry> expenseEntries =
                entryRepository.findByProjectIdAndAccountTypeAndDateRange(projectId, AccountType.EXPENSE, from, to);

        List<ProjectReportDto.LineItem> revenues  = groupByAccount(revenueEntries, false);
        List<ProjectReportDto.LineItem> expenses  = groupByAccount(expenseEntries, true);

        BigDecimal totalRevenue  = revenues.stream().map(ProjectReportDto.LineItem::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalExpenses = expenses.stream().map(ProjectReportDto.LineItem::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        ProjectReportDto.ProjectProfitLoss pl = new ProjectReportDto.ProjectProfitLoss();
        pl.setProjectId(project.getId());
        pl.setProjectName(project.getProjectName());
        pl.setRevenues(revenues);
        pl.setExpenses(expenses);
        pl.setTotalRevenue(totalRevenue);
        pl.setTotalExpenses(totalExpenses);
        pl.setNetProfitLoss(totalRevenue.subtract(totalExpenses));
        return pl;
    }

    // ─── Cash Flow ────────────────────────────────────────────────────────────

    public ProjectReportDto.ProjectCashFlow getCashFlow(Long projectId,
                                                         LocalDate fromDate,
                                                         LocalDate toDate) {
        Project project = getProject(projectId);
        LocalDate from = fromDate != null ? fromDate : LocalDate.of(2000, 1, 1);
        LocalDate to   = toDate   != null ? toDate   : LocalDate.now();

        List<TransactionEntry> entries = entryRepository.findByProjectIdAndDateRange(projectId, from, to);

        // Inflows: credit entries on REVENUE accounts (cash received)
        BigDecimal revenueInflows = entries.stream()
                .filter(e -> e.getAccount().getType() == AccountType.REVENUE)
                .map(e -> orZero(e.getCredit()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Client payments: credit entries on ASSET (receivable) accounts
        BigDecimal clientPayments = entries.stream()
                .filter(e -> e.getAccount().getType() == AccountType.ASSET
                          && e.getAccount().getName().toLowerCase().contains("receiv"))
                .map(e -> orZero(e.getCredit()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Advances: debit on ASSET accounts named "advance"
        BigDecimal advances = entries.stream()
                .filter(e -> e.getAccount().getType() == AccountType.ASSET
                          && e.getAccount().getName().toLowerCase().contains("advance"))
                .map(e -> orZero(e.getDebit()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalInflows = revenueInflows.add(clientPayments).add(advances);

        // Outflows: salary allocations
        BigDecimal salaryPayments = salaryAllocationRepository.sumAllocatedAmountByProjectId(projectId);
        if (salaryPayments == null) salaryPayments = BigDecimal.ZERO;

        // Purchases: debit on ASSET/EXPENSE accounts from purchase transactions
        BigDecimal purchases = entries.stream()
                .filter(e -> e.getAccount().getName().toLowerCase().contains("purchas")
                          || e.getAccount().getName().toLowerCase().contains("inventor"))
                .map(e -> orZero(e.getDebit()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Other operational expenses (EXPENSE accounts minus salary)
        BigDecimal operationalExpenses = entries.stream()
                .filter(e -> e.getAccount().getType() == AccountType.EXPENSE
                          && !e.getAccount().getName().toLowerCase().contains("salary"))
                .map(e -> orZero(e.getDebit()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalOutflows = salaryPayments.add(purchases).add(operationalExpenses);

        ProjectReportDto.ProjectCashFlow cf = new ProjectReportDto.ProjectCashFlow();
        cf.setProjectId(project.getId());
        cf.setProjectName(project.getProjectName());
        cf.setRevenueInflows(revenueInflows);
        cf.setClientPayments(clientPayments);
        cf.setAdvances(advances);
        cf.setTotalInflows(totalInflows);
        cf.setSalaryPayments(salaryPayments);
        cf.setPurchases(purchases);
        cf.setOperationalExpenses(operationalExpenses);
        cf.setTotalOutflows(totalOutflows);
        cf.setNetCashFlow(totalInflows.subtract(totalOutflows));
        return cf;
    }

    // ─── Budget vs Actual ─────────────────────────────────────────────────────

    public ProjectReportDto.BudgetVsActual getBudgetVsActual(Long projectId,
                                                              LocalDate fromDate,
                                                              LocalDate toDate) {
        Project project = getProject(projectId);
        LocalDate from = fromDate != null ? fromDate : LocalDate.of(2000, 1, 1);
        LocalDate to   = toDate   != null ? toDate   : LocalDate.now();

        BigDecimal budget        = project.getBudget() != null ? project.getBudget() : BigDecimal.ZERO;
        BigDecimal actualExpenses = sumByAccountType(projectId, AccountType.EXPENSE, from, to);
        BigDecimal savings       = budget.subtract(actualExpenses);

        BigDecimal variancePercentage = BigDecimal.ZERO;
        if (budget.compareTo(BigDecimal.ZERO) != 0) {
            variancePercentage = savings.divide(budget, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
        }

        ProjectReportDto.BudgetVsActual bva = new ProjectReportDto.BudgetVsActual();
        bva.setProjectId(project.getId());
        bva.setProjectName(project.getProjectName());
        bva.setBudget(budget);
        bva.setActualExpenses(actualExpenses);
        bva.setSavings(savings);
        bva.setVariancePercentage(variancePercentage);
        return bva;
    }

    // ─── Revenue Report ───────────────────────────────────────────────────────

    public List<ProjectReportDto.LineItem> getRevenueReport(Long projectId,
                                                             LocalDate fromDate,
                                                             LocalDate toDate) {
        LocalDate from = fromDate != null ? fromDate : LocalDate.of(2000, 1, 1);
        LocalDate to   = toDate   != null ? toDate   : LocalDate.now();
        List<TransactionEntry> entries =
                entryRepository.findByProjectIdAndAccountTypeAndDateRange(projectId, AccountType.REVENUE, from, to);
        return groupByAccount(entries, false);
    }

    // ─── Expense Report ───────────────────────────────────────────────────────

    public List<ProjectReportDto.LineItem> getExpenseReport(Long projectId,
                                                             LocalDate fromDate,
                                                             LocalDate toDate) {
        LocalDate from = fromDate != null ? fromDate : LocalDate.of(2000, 1, 1);
        LocalDate to   = toDate   != null ? toDate   : LocalDate.now();
        List<TransactionEntry> entries =
                entryRepository.findByProjectIdAndAccountTypeAndDateRange(projectId, AccountType.EXPENSE, from, to);
        return groupByAccount(entries, true);
    }

    // ─── Staff Cost ───────────────────────────────────────────────────────────

    public ProjectReportDto.ProjectStaffCostReport getStaffCostReport(Long projectId) {
        Project project = getProject(projectId);
        List<ProjectSalaryAllocation> allocations = salaryAllocationRepository.findByProjectId(projectId);

        List<ProjectReportDto.StaffCostLine> lines = allocations.stream().map(a -> {
            ProjectReportDto.StaffCostLine line = new ProjectReportDto.StaffCostLine();
            line.setEmployeeId(a.getEmployee().getId());
            line.setEmployeeName(a.getEmployee().getFullName());
            line.setAllocationPercentage(a.getAllocationPercentage());
            line.setAllocatedAmount(a.getAllocatedAmount());
            line.setPayPeriod(a.getPayPeriod());
            return line;
        }).collect(Collectors.toList());

        BigDecimal totalStaffCost = lines.stream()
                .map(ProjectReportDto.StaffCostLine::getAllocatedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        ProjectReportDto.ProjectStaffCostReport report = new ProjectReportDto.ProjectStaffCostReport();
        report.setProjectId(project.getId());
        report.setProjectName(project.getProjectName());
        report.setLines(lines);
        report.setTotalStaffCost(totalStaffCost);
        return report;
    }

    // ─── Trial Balance ────────────────────────────────────────────────────────

    public List<ProjectReportDto.TrialBalanceLine> getTrialBalance(Long projectId,
                                                                    LocalDate fromDate,
                                                                    LocalDate toDate) {
        LocalDate from = fromDate != null ? fromDate : LocalDate.of(2000, 1, 1);
        LocalDate to   = toDate   != null ? toDate   : LocalDate.now();

        List<TransactionEntry> entries = entryRepository.findByProjectIdAndDateRange(projectId, from, to);

        // Group by account
        Map<Long, ProjectReportDto.TrialBalanceLine> map = new LinkedHashMap<>();
        for (TransactionEntry e : entries) {
            Account acct = e.getAccount();
            ProjectReportDto.TrialBalanceLine line = map.computeIfAbsent(acct.getId(), k -> {
                ProjectReportDto.TrialBalanceLine l = new ProjectReportDto.TrialBalanceLine();
                l.setAccountId(acct.getId());
                l.setAccountName(acct.getName());
                l.setAccountType(acct.getType().name());
                l.setTotalDebit(BigDecimal.ZERO);
                l.setTotalCredit(BigDecimal.ZERO);
                l.setBalance(BigDecimal.ZERO);
                return l;
            });
            line.setTotalDebit(line.getTotalDebit().add(orZero(e.getDebit())));
            line.setTotalCredit(line.getTotalCredit().add(orZero(e.getCredit())));
            line.setBalance(line.getTotalDebit().subtract(line.getTotalCredit()));
        }
        return new ArrayList<>(map.values());
    }

    // ─── Project Ledger ───────────────────────────────────────────────────────

    public List<LedgerEntryDto> getProjectLedger(Long projectId,
                                                  LocalDate fromDate,
                                                  LocalDate toDate) {
        LocalDate from = fromDate != null ? fromDate : LocalDate.of(2000, 1, 1);
        LocalDate to   = toDate   != null ? toDate   : LocalDate.now();

        List<TransactionEntry> entries = entryRepository.findByProjectIdAndDateRange(projectId, from, to);

        List<LedgerEntryDto> ledger = new ArrayList<>();
        BigDecimal runningBalance = BigDecimal.ZERO;

        for (TransactionEntry e : entries) {
            BigDecimal debit  = orZero(e.getDebit());
            BigDecimal credit = orZero(e.getCredit());
            runningBalance = runningBalance.add(debit).subtract(credit);

            LedgerEntryDto dto = new LedgerEntryDto();
            dto.setDate(e.getTransaction().getDate());
            dto.setDescription(e.getDescription() != null ? e.getDescription() : e.getTransaction().getDescription());
            dto.setDebit(debit);
            dto.setCredit(credit);
            dto.setBalance(runningBalance);
            dto.setAccountName(e.getAccount().getName());
            ledger.add(dto);
        }
        return ledger;
    }

    // ─── Project Balance Sheet ────────────────────────────────────────────────

    public Map<String, Object> getProjectBalanceSheet(Long projectId,
                                                       LocalDate fromDate,
                                                       LocalDate toDate) {
        LocalDate from = fromDate != null ? fromDate : LocalDate.of(2000, 1, 1);
        LocalDate to   = toDate   != null ? toDate   : LocalDate.now();

        List<TransactionEntry> entries = entryRepository.findByProjectIdAndDateRange(projectId, from, to);

        BigDecimal assets      = BigDecimal.ZERO;
        BigDecimal liabilities = BigDecimal.ZERO;
        BigDecimal equity      = BigDecimal.ZERO;

        for (TransactionEntry e : entries) {
            BigDecimal net = orZero(e.getDebit()).subtract(orZero(e.getCredit()));
            switch (e.getAccount().getType()) {
                case ASSET     -> assets      = assets.add(net);
                case LIABILITY -> liabilities = liabilities.add(net.negate());
                case EQUITY    -> equity      = equity.add(net.negate());
                default        -> { /* REVENUE/EXPENSE go to P&L */ }
            }
        }

        Map<String, Object> bs = new LinkedHashMap<>();
        bs.put("projectId", projectId);
        bs.put("assets", assets);
        bs.put("liabilities", liabilities);
        bs.put("equity", equity);
        bs.put("totalLiabilitiesAndEquity", liabilities.add(equity));
        return bs;
    }

    // ─── Profitability ────────────────────────────────────────────────────────

    public Map<String, Object> getProfitability(Long companyId) {
        List<Project> projects = projectRepository.findByCompanyId(companyId);
        LocalDate from = LocalDate.of(2000, 1, 1);
        LocalDate to   = LocalDate.now();

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Project p : projects) {
            BigDecimal revenue  = sumByAccountType(p.getId(), AccountType.REVENUE, from, to);
            BigDecimal expenses = sumByAccountType(p.getId(), AccountType.EXPENSE, from, to);
            BigDecimal profit   = revenue.subtract(expenses);
            BigDecimal margin   = BigDecimal.ZERO;
            if (revenue.compareTo(BigDecimal.ZERO) != 0) {
                margin = profit.divide(revenue, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("projectId",   p.getId());
            row.put("projectCode", p.getProjectCode());
            row.put("projectName", p.getProjectName());
            row.put("status",      p.getStatus().name());
            row.put("revenue",     revenue);
            row.put("expenses",    expenses);
            row.put("netProfit",   profit);
            row.put("marginPct",   margin);
            rows.add(row);
        }
        return Map.of("projects", rows);
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private Project getProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
    }

    private BigDecimal sumByAccountType(Long projectId, AccountType type,
                                         LocalDate from, LocalDate to) {
        List<TransactionEntry> entries =
                entryRepository.findByProjectIdAndAccountTypeAndDateRange(projectId, type, from, to);

        // For REVENUE: credit-normal → net = credit - debit
        // For EXPENSE: debit-normal → net = debit - credit
        return entries.stream().map(e -> {
            if (type == AccountType.REVENUE) {
                return orZero(e.getCredit()).subtract(orZero(e.getDebit()));
            } else {
                return orZero(e.getDebit()).subtract(orZero(e.getCredit()));
            }
        }).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal computeNetCashFlow(Long projectId, LocalDate from, LocalDate to) {
        ProjectReportDto.ProjectCashFlow cf = getCashFlow(projectId, from, to);
        return cf.getNetCashFlow();
    }

    /**
     * Groups transaction entries by account name and sums the relevant side.
     * isDebitNormal=true for EXPENSE, false for REVENUE.
     */
    private List<ProjectReportDto.LineItem> groupByAccount(List<TransactionEntry> entries,
                                                             boolean isDebitNormal) {
        Map<String, BigDecimal> grouped = new LinkedHashMap<>();
        for (TransactionEntry e : entries) {
            String key = e.getAccount().getName();
            BigDecimal amount = isDebitNormal
                    ? orZero(e.getDebit()).subtract(orZero(e.getCredit()))
                    : orZero(e.getCredit()).subtract(orZero(e.getDebit()));
            grouped.merge(key, amount, BigDecimal::add);
        }
        return grouped.entrySet().stream()
                .map(en -> new ProjectReportDto.LineItem(en.getKey(), "", en.getValue()))
                .collect(Collectors.toList());
    }

    private BigDecimal orZero(BigDecimal val) {
        return val != null ? val : BigDecimal.ZERO;
    }
}