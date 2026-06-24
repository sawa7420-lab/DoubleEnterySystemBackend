package com.accounting.repository;

import com.accounting.model.ProjectStaff;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProjectStaffRepository extends JpaRepository<ProjectStaff, Long> {
    List<ProjectStaff> findByProjectId(Long projectId);
    List<ProjectStaff> findByProjectIdAndActiveTrue(Long projectId);
    List<ProjectStaff> findByEmployeeIdAndActiveTrue(Long employeeId);
    List<ProjectStaff> findByEmployeeId(Long employeeId);
    Optional<ProjectStaff> findByProjectIdAndEmployeeId(Long projectId, Long employeeId);
}