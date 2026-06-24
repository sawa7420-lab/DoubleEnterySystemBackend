package com.accounting.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ProjectStaffRequest {
    private Long projectId;
    private Long employeeId;
    private String designation;
    private LocalDate joiningDate;
    private LocalDate leavingDate;
    private BigDecimal allocationPercentage;
    private boolean active = true;

    public ProjectStaffRequest() {}

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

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