package com.accounting.dto;

import java.math.BigDecimal;

public class TransactionEntryDto {
    private Long id;
    private Long accountId;
    private String accountName;
    private String accountType;
    private BigDecimal debit;
    private BigDecimal credit;

    // ✅ FIX: Project tagging — these fields were missing, so project entries
    //         were never saved on TransactionEntry, causing project reports to
    //         return empty results even though transactions existed.
    private Long projectId;
    private Long costCenterId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public BigDecimal getDebit() { return debit; }
    public void setDebit(BigDecimal debit) { this.debit = debit; }

    public BigDecimal getCredit() { return credit; }
    public void setCredit(BigDecimal credit) { this.credit = credit; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public Long getCostCenterId() { return costCenterId; }
    public void setCostCenterId(Long costCenterId) { this.costCenterId = costCenterId; }
}
