package com.accounting.service;

import com.accounting.dto.ProjectStaffRequest;
import com.accounting.model.*;
import com.accounting.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ProjectStaffService {

    private final ProjectStaffRepository staffRepository;
    private final ProjectRepository projectRepository;
    private final EmployeeRepository employeeRepository;

    public ProjectStaffService(ProjectStaffRepository staffRepository,
                               ProjectRepository projectRepository,
                               EmployeeRepository employeeRepository) {
        this.staffRepository = staffRepository;
        this.projectRepository = projectRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<ProjectStaff> getByProject(Long projectId) {
        return staffRepository.findByProjectId(projectId);
    }

    public List<ProjectStaff> getActiveByProject(Long projectId) {
        return staffRepository.findByProjectIdAndActiveTrue(projectId);
    }

    public List<ProjectStaff> getByEmployee(Long employeeId) {
        return staffRepository.findByEmployeeId(employeeId);
    }

    public List<ProjectStaff> getActiveByEmployee(Long employeeId) {
        return staffRepository.findByEmployeeIdAndActiveTrue(employeeId);
    }

    public ProjectStaff getById(Long id) {
        return staffRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project staff record not found: " + id));
    }

    @Transactional
    public ProjectStaff assign(ProjectStaffRequest req) {
        Project project = projectRepository.findById(req.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));
        Employee employee = employeeRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        // Warn if total allocation exceeds 100% for this employee
        BigDecimal existingTotal = staffRepository.findByEmployeeIdAndActiveTrue(req.getEmployeeId())
                .stream()
                .map(ProjectStaff::getAllocationPercentage)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal newTotal = existingTotal.add(
                req.getAllocationPercentage() != null ? req.getAllocationPercentage() : BigDecimal.ZERO);

        if (newTotal.compareTo(new BigDecimal("100")) > 0) {
            throw new RuntimeException(
                    "Total allocation for employee " + employee.getFullName() +
                    " would exceed 100%. Current: " + existingTotal + "%, requested: " + req.getAllocationPercentage() + "%");
        }

        ProjectStaff staff = new ProjectStaff();
        staff.setProject(project);
        staff.setEmployee(employee);
        staff.setDesignation(req.getDesignation());
        staff.setJoiningDate(req.getJoiningDate());
        staff.setLeavingDate(req.getLeavingDate());
        staff.setAllocationPercentage(req.getAllocationPercentage() != null ? req.getAllocationPercentage() : BigDecimal.ZERO);
        staff.setActive(req.isActive());
        return staffRepository.save(staff);
    }

    @Transactional
    public ProjectStaff update(Long id, ProjectStaffRequest req) {
        ProjectStaff staff = getById(id);
        staff.setDesignation(req.getDesignation());
        staff.setJoiningDate(req.getJoiningDate());
        staff.setLeavingDate(req.getLeavingDate());
        if (req.getAllocationPercentage() != null) staff.setAllocationPercentage(req.getAllocationPercentage());
        staff.setActive(req.isActive());
        return staffRepository.save(staff);
    }

    @Transactional
    public void remove(Long id) {
        staffRepository.deleteById(id);
    }
}