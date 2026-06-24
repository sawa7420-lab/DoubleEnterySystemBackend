package com.accounting.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Aggregated DTOs for all project accounting reports.
 * Kept in one file to reduce file count while keeping the API clean.
 */
public class ProjectReportDto {

    // ─── Project Dashboard ──────────────────────────────────────────────────

    public static class ProjectDashboard {
        private Long projectId;
        private String projectCode;
        private String projectName;
        private String clientName;
        private String status;
        private BigDecimal budget;
        private BigDecimal totalRevenue;
        private BigDecimal totalExpenses;
        private BigDecimal netProfitLoss;
        private BigDecimal savings;          // budget - actual expenses
        private BigDecimal netCashFlow;
        private int staffCount;

        public ProjectDashboard() {}

        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }

        public String getProjectCode() { return projectCode; }
        public void setProjectCode(String projectCode) { this.projectCode = projectCode; }

        public String getProjectName() { return projectName; }
        public void setProjectName(String projectName) { this.projectName = projectName; }

        public String getClientName() { return clientName; }
        public void setClientName(String clientName) { this.clientName = clientName; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public BigDecimal getBudget() { return budget; }
        public void setBudget(BigDecimal budget) { this.budget = budget; }

        public BigDecimal getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

        public BigDecimal getTotalExpenses() { return totalExpenses; }
        public void setTotalExpenses(BigDecimal totalExpenses) { this.totalExpenses = totalExpenses; }

        public BigDecimal getNetProfitLoss() { return netProfitLoss; }
        public void setNetProfitLoss(BigDecimal netProfitLoss) { this.netProfitLoss = netProfitLoss; }

        public BigDecimal getSavings() { return savings; }
        public void setSavings(BigDecimal savings) { this.savings = savings; }

        public BigDecimal getNetCashFlow() { return netCashFlow; }
        public void setNetCashFlow(BigDecimal netCashFlow) { this.netCashFlow = netCashFlow; }

        public int getStaffCount() { return staffCount; }
        public void setStaffCount(int staffCount) { this.staffCount = staffCount; }
    }

    // ─── Project P&L ────────────────────────────────────────────────────────

    public static class ProjectProfitLoss {
        private Long projectId;
        private String projectName;
        private List<LineItem> revenues;
        private List<LineItem> expenses;
        private BigDecimal totalRevenue;
        private BigDecimal totalExpenses;
        private BigDecimal netProfitLoss;

        public ProjectProfitLoss() {}

        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }

        public String getProjectName() { return projectName; }
        public void setProjectName(String projectName) { this.projectName = projectName; }

        public List<LineItem> getRevenues() { return revenues; }
        public void setRevenues(List<LineItem> revenues) { this.revenues = revenues; }

        public List<LineItem> getExpenses() { return expenses; }
        public void setExpenses(List<LineItem> expenses) { this.expenses = expenses; }

        public BigDecimal getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

        public BigDecimal getTotalExpenses() { return totalExpenses; }
        public void setTotalExpenses(BigDecimal totalExpenses) { this.totalExpenses = totalExpenses; }

        public BigDecimal getNetProfitLoss() { return netProfitLoss; }
        public void setNetProfitLoss(BigDecimal netProfitLoss) { this.netProfitLoss = netProfitLoss; }
    }

    // ─── Project Cash Flow ───────────────────────────────────────────────────

    public static class ProjectCashFlow {
        private Long projectId;
        private String projectName;

        // Inflows
        private BigDecimal revenueInflows;
        private BigDecimal clientPayments;
        private BigDecimal advances;
        private BigDecimal totalInflows;

        // Outflows
        private BigDecimal salaryPayments;
        private BigDecimal purchases;
        private BigDecimal operationalExpenses;
        private BigDecimal totalOutflows;

        private BigDecimal netCashFlow;

        public ProjectCashFlow() {}

        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }

        public String getProjectName() { return projectName; }
        public void setProjectName(String projectName) { this.projectName = projectName; }

        public BigDecimal getRevenueInflows() { return revenueInflows; }
        public void setRevenueInflows(BigDecimal revenueInflows) { this.revenueInflows = revenueInflows; }

        public BigDecimal getClientPayments() { return clientPayments; }
        public void setClientPayments(BigDecimal clientPayments) { this.clientPayments = clientPayments; }

        public BigDecimal getAdvances() { return advances; }
        public void setAdvances(BigDecimal advances) { this.advances = advances; }

        public BigDecimal getTotalInflows() { return totalInflows; }
        public void setTotalInflows(BigDecimal totalInflows) { this.totalInflows = totalInflows; }

        public BigDecimal getSalaryPayments() { return salaryPayments; }
        public void setSalaryPayments(BigDecimal salaryPayments) { this.salaryPayments = salaryPayments; }

        public BigDecimal getPurchases() { return purchases; }
        public void setPurchases(BigDecimal purchases) { this.purchases = purchases; }

        public BigDecimal getOperationalExpenses() { return operationalExpenses; }
        public void setOperationalExpenses(BigDecimal operationalExpenses) { this.operationalExpenses = operationalExpenses; }

        public BigDecimal getTotalOutflows() { return totalOutflows; }
        public void setTotalOutflows(BigDecimal totalOutflows) { this.totalOutflows = totalOutflows; }

        public BigDecimal getNetCashFlow() { return netCashFlow; }
        public void setNetCashFlow(BigDecimal netCashFlow) { this.netCashFlow = netCashFlow; }
    }

    // ─── Budget vs Actual ────────────────────────────────────────────────────

    public static class BudgetVsActual {
        private Long projectId;
        private String projectName;
        private BigDecimal budget;
        private BigDecimal actualExpenses;
        private BigDecimal savings;
        private BigDecimal variancePercentage;

        public BudgetVsActual() {}

        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }

        public String getProjectName() { return projectName; }
        public void setProjectName(String projectName) { this.projectName = projectName; }

        public BigDecimal getBudget() { return budget; }
        public void setBudget(BigDecimal budget) { this.budget = budget; }

        public BigDecimal getActualExpenses() { return actualExpenses; }
        public void setActualExpenses(BigDecimal actualExpenses) { this.actualExpenses = actualExpenses; }

        public BigDecimal getSavings() { return savings; }
        public void setSavings(BigDecimal savings) { this.savings = savings; }

        public BigDecimal getVariancePercentage() { return variancePercentage; }
        public void setVariancePercentage(BigDecimal variancePercentage) { this.variancePercentage = variancePercentage; }
    }

    // ─── Staff Cost ──────────────────────────────────────────────────────────

    public static class StaffCostLine {
        private Long employeeId;
        private String employeeName;
        private BigDecimal allocationPercentage;
        private BigDecimal allocatedAmount;
        private String payPeriod;

        public StaffCostLine() {}

        public Long getEmployeeId() { return employeeId; }
        public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

        public String getEmployeeName() { return employeeName; }
        public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

        public BigDecimal getAllocationPercentage() { return allocationPercentage; }
        public void setAllocationPercentage(BigDecimal allocationPercentage) { this.allocationPercentage = allocationPercentage; }

        public BigDecimal getAllocatedAmount() { return allocatedAmount; }
        public void setAllocatedAmount(BigDecimal allocatedAmount) { this.allocatedAmount = allocatedAmount; }

        public String getPayPeriod() { return payPeriod; }
        public void setPayPeriod(String payPeriod) { this.payPeriod = payPeriod; }
    }

    public static class ProjectStaffCostReport {
        private Long projectId;
        private String projectName;
        private List<StaffCostLine> lines;
        private BigDecimal totalStaffCost;

        public ProjectStaffCostReport() {}

        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }

        public String getProjectName() { return projectName; }
        public void setProjectName(String projectName) { this.projectName = projectName; }

        public List<StaffCostLine> getLines() { return lines; }
        public void setLines(List<StaffCostLine> lines) { this.lines = lines; }

        public BigDecimal getTotalStaffCost() { return totalStaffCost; }
        public void setTotalStaffCost(BigDecimal totalStaffCost) { this.totalStaffCost = totalStaffCost; }
    }

    // ─── Reusable line item ──────────────────────────────────────────────────

    public static class LineItem {
        private String accountName;
        private String accountType;
        private BigDecimal amount;

        public LineItem() {}
        public LineItem(String accountName, String accountType, BigDecimal amount) {
            this.accountName = accountName;
            this.accountType = accountType;
            this.amount = amount;
        }

        public String getAccountName() { return accountName; }
        public void setAccountName(String accountName) { this.accountName = accountName; }

        public String getAccountType() { return accountType; }
        public void setAccountType(String accountType) { this.accountType = accountType; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
    }

    // ─── Trial Balance line ──────────────────────────────────────────────────

    public static class TrialBalanceLine {
        private Long accountId;
        private String accountName;
        private String accountType;
        private BigDecimal totalDebit;
        private BigDecimal totalCredit;
        private BigDecimal balance;

        public TrialBalanceLine() {}

        public Long getAccountId() { return accountId; }
        public void setAccountId(Long accountId) { this.accountId = accountId; }

        public String getAccountName() { return accountName; }
        public void setAccountName(String accountName) { this.accountName = accountName; }

        public String getAccountType() { return accountType; }
        public void setAccountType(String accountType) { this.accountType = accountType; }

        public BigDecimal getTotalDebit() { return totalDebit; }
        public void setTotalDebit(BigDecimal totalDebit) { this.totalDebit = totalDebit; }

        public BigDecimal getTotalCredit() { return totalCredit; }
        public void setTotalCredit(BigDecimal totalCredit) { this.totalCredit = totalCredit; }

        public BigDecimal getBalance() { return balance; }
        public void setBalance(BigDecimal balance) { this.balance = balance; }
    }
}