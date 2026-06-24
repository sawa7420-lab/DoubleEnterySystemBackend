package com.accounting.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "project_staff")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ProjectStaff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "project_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company", "costCenter", "manager"})
    private Project project;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "company", "department", "designation"})
    private Employee employee;

    private String designation;

    @Column(nullable = false)
    private LocalDate joiningDate;

    private LocalDate leavingDate;

    /**
     * Percentage of salary to allocate to this project (0.00 – 100.00).
     * When an employee works on multiple projects the sum across all active
     * ProjectStaff records for that employee should equal 100.
     */
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal allocationPercentage = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean active = true;

    public ProjectStaff() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }

    public LocalDate getLeavingDate() { return leavingDate; }
    public void setLeavingDate(LocalDate leavingDate) { this.leavingDate = leavingDate; }

    public BigDecimal getAllocationPercentage() { return allocationPercentage; }
    public void setAllocationPercentage(BigDecimal allocationPercentage) { this.allocationPercentage = allocationPercentage; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}