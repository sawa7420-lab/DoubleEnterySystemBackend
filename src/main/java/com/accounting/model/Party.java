package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "parties")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Party {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PartyType type;

    private String phone;

    private String address;

    // Scoped to a company — each company manages its own customers/vendors
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "owner"})
    private Company company;

    public Party() {}

    public Party(String name, PartyType type, String phone, String address, Company company) {
        this.name    = name;
        this.type    = type;
        this.phone   = phone;
        this.address = address;
        this.company = company;
    }

    public Long getId()              { return id; }
    public void setId(Long id)       { this.id = id; }

    public String getName()          { return name; }
    public void setName(String name) { this.name = name; }

    public PartyType getType()             { return type; }
    public void setType(PartyType type)    { this.type = type; }

    public String getPhone()               { return phone; }
    public void setPhone(String phone)     { this.phone = phone; }

    public String getAddress()             { return address; }
    public void setAddress(String address) { this.address = address; }

    public Company getCompany()            { return company; }
    public void setCompany(Company company){ this.company = company; }
}