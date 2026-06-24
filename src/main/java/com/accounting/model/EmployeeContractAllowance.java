package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "employee_contract_allowances")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class EmployeeContractAllowance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private EmployeeContract contract;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "allowance_type_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company"})
    private AllowanceType allowanceType;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    public EmployeeContractAllowance() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public EmployeeContract getContract() { return contract; }
    public void setContract(EmployeeContract contract) { this.contract = contract; }

    public AllowanceType getAllowanceType() { return allowanceType; }
    public void setAllowanceType(AllowanceType allowanceType) { this.allowanceType = allowanceType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}