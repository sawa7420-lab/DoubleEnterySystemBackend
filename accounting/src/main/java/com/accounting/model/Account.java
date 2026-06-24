package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "accounts")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Company company;

    public enum AccountType {
        ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE
    }

    public Account() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public AccountType getType() { return type; }
    public void setType(AccountType type) { this.type = type; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String name;
        private AccountType type;
        private Company company;

        public Builder name(String name) { this.name = name; return this; }
        public Builder type(AccountType type) { this.type = type; return this; }
        public Builder company(Company company) { this.company = company; return this; }

        public Account build() {
            Account a = new Account();
            a.name = this.name;
            a.type = this.type;
            a.company = this.company;
            return a;
        }
    }
}