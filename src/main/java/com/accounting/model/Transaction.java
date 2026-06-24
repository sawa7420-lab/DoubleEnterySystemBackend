package com.accounting.model;

import com.accounting.model.User;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "transactions")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User createdBy;

    // ✅ Project Accounting: nullable project tag
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company", "costCenter", "manager"})
    private Project project;

    // ✅ Project Accounting: nullable cost center tag
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_center_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company"})
    private CostCenter costCenter;

    @OneToMany(mappedBy = "transaction",
               cascade = CascadeType.ALL,
               orphanRemoval = true,
               fetch = FetchType.EAGER)
    private List<TransactionEntry> entries = new ArrayList<>();

    public Transaction() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public CostCenter getCostCenter() { return costCenter; }
    public void setCostCenter(CostCenter costCenter) { this.costCenter = costCenter; }

    public List<TransactionEntry> getEntries() { return entries; }
    public void setEntries(List<TransactionEntry> entries) { this.entries = entries; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private LocalDate date;
        private String description;
        private Company company;
        private User createdBy;
        private Project project;
        private CostCenter costCenter;
        private List<TransactionEntry> entries;

        public Builder date(LocalDate date) { this.date = date; return this; }
        public Builder description(String d) { this.description = d; return this; }
        public Builder company(Company company) { this.company = company; return this; }
        public Builder createdBy(User createdBy) { this.createdBy = createdBy; return this; }
        public Builder project(Project project) { this.project = project; return this; }
        public Builder costCenter(CostCenter costCenter) { this.costCenter = costCenter; return this; }
        public Builder entries(List<TransactionEntry> entries) { this.entries = entries; return this; }

        public Transaction build() {
            Transaction t = new Transaction();
            t.date = this.date;
            t.description = this.description;
            t.company = this.company;
            t.createdBy = this.createdBy;
            t.project = this.project;
            t.costCenter = this.costCenter;
            t.entries = this.entries != null ? this.entries : new ArrayList<>();
            return t;
        }
    }
}