package com.accounting.service;

import com.accounting.dto.EmployeeRequest;
import com.accounting.dto.EmployeeResponse;
import com.accounting.model.*;
import com.accounting.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final DesignationRepository designationRepository;
    private final CompanyRepository companyRepository;

    public EmployeeService(EmployeeRepository employeeRepository,
                           DepartmentRepository departmentRepository,
                           DesignationRepository designationRepository,
                           CompanyRepository companyRepository) {
        this.employeeRepository   = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.designationRepository = designationRepository;
        this.companyRepository    = companyRepository;
    }

    public List<EmployeeResponse> getByCompany(Long companyId) {
        return employeeRepository.findByCompanyIdOrderByFirstNameAsc(companyId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<EmployeeResponse> getActiveByCompany(Long companyId) {
        return employeeRepository
                .findByCompanyIdAndStatusOrderByFirstNameAsc(companyId, EmploymentStatus.ACTIVE)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public EmployeeResponse getById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest req) {
        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        if (req.getEmployeeCode() != null && !req.getEmployeeCode().isBlank()) {
            if (employeeRepository.existsByEmployeeCodeAndCompanyId(req.getEmployeeCode(), req.getCompanyId())) {
                throw new RuntimeException("Employee code already exists in this company");
            }
        }

        Employee emp = new Employee();
        mapFields(emp, req, company);
        return toResponse(employeeRepository.save(emp));
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest req) {
        Employee emp = findById(id);
        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        if (req.getEmployeeCode() != null && !req.getEmployeeCode().isBlank()
                && !req.getEmployeeCode().equals(emp.getEmployeeCode())) {
            if (employeeRepository.existsByEmployeeCodeAndCompanyId(req.getEmployeeCode(), req.getCompanyId())) {
                throw new RuntimeException("Employee code already exists in this company");
            }
        }

        mapFields(emp, req, company);
        return toResponse(employeeRepository.save(emp));
    }

    @Transactional
    public void delete(Long id) {
        findById(id);
        employeeRepository.deleteById(id);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Employee findById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + id));
    }

    private void mapFields(Employee emp, EmployeeRequest req, Company company) {
        emp.setFirstName(req.getFirstName());
        emp.setLastName(req.getLastName());
        emp.setEmployeeCode(req.getEmployeeCode());
        emp.setEmail(req.getEmail());
        emp.setPhone(req.getPhone());
        emp.setAddress(req.getAddress());
        emp.setCnic(req.getCnic());
        emp.setJoiningDate(req.getJoiningDate());
        emp.setCompany(company);

        if (req.getStatus() != null && !req.getStatus().isBlank()) {
            emp.setStatus(EmploymentStatus.valueOf(req.getStatus().toUpperCase()));
        }

        Department dept = null;
        if (req.getDepartmentId() != null) {
            dept = departmentRepository.findById(req.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Department not found"));
        }
        emp.setDepartment(dept);

        Designation desig = null;
        if (req.getDesignationId() != null) {
            desig = designationRepository.findById(req.getDesignationId())
                    .orElseThrow(() -> new RuntimeException("Designation not found"));
        }
        emp.setDesignation(desig);
    }

    public EmployeeResponse toResponse(Employee emp) {
        EmployeeResponse r = new EmployeeResponse();
        r.setId(emp.getId());
        r.setFirstName(emp.getFirstName());
        r.setLastName(emp.getLastName());
        r.setFullName(emp.getFullName());
        r.setEmployeeCode(emp.getEmployeeCode());
        r.setEmail(emp.getEmail());
        r.setPhone(emp.getPhone());
        r.setAddress(emp.getAddress());
        r.setCnic(emp.getCnic());
        r.setJoiningDate(emp.getJoiningDate());
        r.setStatus(emp.getStatus() != null ? emp.getStatus().name() : null);
        r.setCompanyId(emp.getCompany() != null ? emp.getCompany().getId() : null);

        if (emp.getDepartment() != null) {
            r.setDepartmentId(emp.getDepartment().getId());
            r.setDepartmentName(emp.getDepartment().getName());
        }
        if (emp.getDesignation() != null) {
            r.setDesignationId(emp.getDesignation().getId());
            r.setDesignationName(emp.getDesignation().getName());
        }
        return r;
    }
}