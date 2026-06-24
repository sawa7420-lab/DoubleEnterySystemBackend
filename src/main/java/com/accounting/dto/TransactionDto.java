package com.accounting.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public class TransactionDto {
    private Long id;

    @NotNull
    private LocalDate date;

    private String description;

    @NotNull
    private Long companyId;

    @NotNull
    private List<TransactionEntryDto> entries;

    // ✅ FIX: Optional project tag at the transaction header level.
    //         When set, all entries in this transaction that do NOT have their
    //         own projectId will inherit this value automatically in TransactionService.
    private Long projectId;
    private Long costCenterId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }

    public List<TransactionEntryDto> getEntries() { return entries; }
    public void setEntries(List<TransactionEntryDto> entries) { this.entries = entries; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public Long getCostCenterId() { return costCenterId; }
    public void setCostCenterId(Long costCenterId) { this.costCenterId = costCenterId; }
}
