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
}