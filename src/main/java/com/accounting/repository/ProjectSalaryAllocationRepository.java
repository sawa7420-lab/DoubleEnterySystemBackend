package com.accounting.repository;

import com.accounting.model.ProjectSalaryAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface ProjectSalaryAllocationRepository extends JpaRepository<ProjectSalaryAllocation, Long> {
    List<ProjectSalaryAllocation> findByProjectId(Long projectId);
    List<ProjectSalaryAllocation> findByEmployeeId(Long employeeId);
    List<ProjectSalaryAllocation> findByPayrollDetailId(Long payrollDetailId);

    @Query("SELECT COALESCE(SUM(a.allocatedAmount), 0) FROM ProjectSalaryAllocation a WHERE a.project.id = :projectId")
    BigDecimal sumAllocatedAmountByProjectId(@Param("projectId") Long projectId);
}