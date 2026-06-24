package com.accounting.service;

import com.accounting.dto.ProjectRequest;
import com.accounting.model.*;
import com.accounting.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final CompanyRepository companyRepository;
    private final CostCenterRepository costCenterRepository;
    private final EmployeeRepository employeeRepository;

    public ProjectService(ProjectRepository projectRepository,
                          CompanyRepository companyRepository,
                          CostCenterRepository costCenterRepository,
                          EmployeeRepository employeeRepository) {
        this.projectRepository = projectRepository;
        this.companyRepository = companyRepository;
        this.costCenterRepository = costCenterRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Project> getByCompany(Long companyId) {
        return projectRepository.findByCompanyId(companyId);
    }

    public List<Project> getByCompanyAndStatus(Long companyId, ProjectStatus status) {
        return projectRepository.findByCompanyIdAndStatus(companyId, status);
    }

    public Project getById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found: " + id));
    }

    @Transactional
    public Project create(ProjectRequest req) {
        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        if (projectRepository.existsByProjectCodeAndCompanyId(req.getProjectCode(), req.getCompanyId())) {
            throw new RuntimeException("Project code already exists: " + req.getProjectCode());
        }

        Project project = new Project();
        project.setProjectCode(req.getProjectCode());
        project.setProjectName(req.getProjectName());
        project.setClientName(req.getClientName());
        project.setDescription(req.getDescription());
        project.setBudget(req.getBudget());
        project.setStartDate(req.getStartDate());
        project.setEndDate(req.getEndDate());
        project.setStatus(req.getStatus() != null ? req.getStatus() : ProjectStatus.ACTIVE);
        project.setCompany(company);

        if (req.getCostCenterId() != null) {
            CostCenter cc = costCenterRepository.findById(req.getCostCenterId())
                    .orElseThrow(() -> new RuntimeException("Cost center not found"));
            project.setCostCenter(cc);
        }

        if (req.getManagerId() != null) {
            Employee manager = employeeRepository.findById(req.getManagerId())
                    .orElseThrow(() -> new RuntimeException("Manager (employee) not found"));
            project.setManager(manager);
        }

        return projectRepository.save(project);
    }

    @Transactional
    public Project update(Long id, ProjectRequest req) {
        Project project = getById(id);
        project.setProjectName(req.getProjectName());
        project.setClientName(req.getClientName());
        project.setDescription(req.getDescription());
        project.setBudget(req.getBudget());
        project.setStartDate(req.getStartDate());
        project.setEndDate(req.getEndDate());
        if (req.getStatus() != null) project.setStatus(req.getStatus());

        if (req.getCostCenterId() != null) {
            CostCenter cc = costCenterRepository.findById(req.getCostCenterId())
                    .orElseThrow(() -> new RuntimeException("Cost center not found"));
            project.setCostCenter(cc);
        }

        if (req.getManagerId() != null) {
            Employee manager = employeeRepository.findById(req.getManagerId())
                    .orElseThrow(() -> new RuntimeException("Manager not found"));
            project.setManager(manager);
        }

        return projectRepository.save(project);
    }

    @Transactional
    public void delete(Long id) {
        projectRepository.deleteById(id);
    }
}