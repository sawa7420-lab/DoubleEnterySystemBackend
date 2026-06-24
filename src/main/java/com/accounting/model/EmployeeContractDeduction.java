package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "employee_contract_deductions")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class EmployeeContractDeduction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private EmployeeContract contract;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "deduction_type_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company"})
    private DeductionType deductionType;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    public EmployeeContractDeduction() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public EmployeeContract getContract() { return contract; }
    public void setContract(EmployeeContract contract) { this.contract = contract; }

    public DeductionType getDeductionType() { return deductionType; }
    public void setDeductionType(DeductionType deductionType) { this.deductionType = deductionType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}