package com.accounting.dto;

import java.math.BigDecimal;
import java.util.List;

public class ProfitLossDto {

    private List<AccountBalanceDto> revenues;
    private List<AccountBalanceDto> expenses;
    private BigDecimal totalRevenue;
    private BigDecimal totalExpenses;
    private BigDecimal grossProfit;
    private BigDecimal netProfit;
    private boolean profitable;

    public List<AccountBalanceDto> getRevenues() { return revenues; }
    public void setRevenues(List<AccountBalanceDto> revenues) { this.revenues = revenues; }

    public List<AccountBalanceDto> getExpenses() { return expenses; }
    public void setExpenses(List<AccountBalanceDto> expenses) { this.expenses = expenses; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public BigDecimal getTotalExpenses() { return totalExpenses; }
    public void setTotalExpenses(BigDecimal totalExpenses) { this.totalExpenses = totalExpenses; }

    public BigDecimal getGrossProfit() { return grossProfit; }
    public void setGrossProfit(BigDecimal grossProfit) { this.grossProfit = grossProfit; }

    public BigDecimal getNetProfit() { return netProfit; }
    public void setNetProfit(BigDecimal netProfit) { this.netProfit = netProfit; }

    public boolean isProfitable() { return profitable; }
    public void setProfitable(boolean profitable) { this.profitable = profitable; }

    // ── Inner DTO (same shape as BalanceSheetDto.AccountBalanceDto) ──────────
    public static class AccountBalanceDto {
        private Long accountId;
        private String accountName;
        private BigDecimal amount;

        public Long getAccountId() { return accountId; }
        public void setAccountId(Long accountId) { this.accountId = accountId; }

        public String getAccountName() { return accountName; }
        public void setAccountName(String accountName) { this.accountName = accountName; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
    }
}