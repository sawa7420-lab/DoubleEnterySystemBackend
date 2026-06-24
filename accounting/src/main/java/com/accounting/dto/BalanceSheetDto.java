package com.accounting.dto;

import java.math.BigDecimal;
import java.util.List;

public class BalanceSheetDto {
    private List<AccountBalanceDto> assets;
    private List<AccountBalanceDto> liabilities;
    private List<AccountBalanceDto> equity;
    private BigDecimal totalAssets;
    private BigDecimal totalLiabilities;
    private BigDecimal totalEquity;
    private BigDecimal totalLiabilitiesAndEquity;
    private BigDecimal totalRevenue;
    private BigDecimal totalExpenses;
    private BigDecimal netIncome;
    private boolean balanced;

    public List<AccountBalanceDto> getAssets() { return assets; }
    public void setAssets(List<AccountBalanceDto> assets) { this.assets = assets; }

    public List<AccountBalanceDto> getLiabilities() { return liabilities; }
    public void setLiabilities(List<AccountBalanceDto> liabilities) { this.liabilities = liabilities; }

    public List<AccountBalanceDto> getEquity() { return equity; }
    public void setEquity(List<AccountBalanceDto> equity) { this.equity = equity; }

    public BigDecimal getTotalAssets() { return totalAssets; }
    public void setTotalAssets(BigDecimal totalAssets) { this.totalAssets = totalAssets; }

    public BigDecimal getTotalLiabilities() { return totalLiabilities; }
    public void setTotalLiabilities(BigDecimal totalLiabilities) { this.totalLiabilities = totalLiabilities; }

    public BigDecimal getTotalEquity() { return totalEquity; }
    public void setTotalEquity(BigDecimal totalEquity) { this.totalEquity = totalEquity; }

    public BigDecimal getTotalLiabilitiesAndEquity() { return totalLiabilitiesAndEquity; }
    public void setTotalLiabilitiesAndEquity(BigDecimal v) { this.totalLiabilitiesAndEquity = v; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public BigDecimal getTotalExpenses() { return totalExpenses; }
    public void setTotalExpenses(BigDecimal totalExpenses) { this.totalExpenses = totalExpenses; }

    public BigDecimal getNetIncome() { return netIncome; }
    public void setNetIncome(BigDecimal netIncome) { this.netIncome = netIncome; }

    public boolean isBalanced() { return balanced; }
    public void setBalanced(boolean balanced) { this.balanced = balanced; }

    public static class AccountBalanceDto {
        private Long accountId;
        private String accountName;
        private BigDecimal balance;

        public Long getAccountId() { return accountId; }
        public void setAccountId(Long accountId) { this.accountId = accountId; }

        public String getAccountName() { return accountName; }
        public void setAccountName(String accountName) { this.accountName = accountName; }

        public BigDecimal getBalance() { return balance; }
        public void setBalance(BigDecimal balance) { this.balance = balance; }
    }
}