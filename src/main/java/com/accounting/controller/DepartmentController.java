package com.accounting.controller;

import com.accounting.model.Department;
import com.accounting.model.Company;
import com.accounting.repository.CompanyRepository;
import com.accounting.repository.DepartmentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentRepository departmentRepository;
    private final CompanyRepository companyRepository;

    public DepartmentController(DepartmentRepository departmentRepository,
                                CompanyRepository companyRepository) {
        this.departmentRepository = departmentRepository;
        this.companyRepository    = companyRepository;
    }

    @GetMapping
    public ResponseEntity<List<Department>> getAll(@RequestParam Long companyId) {
        return ResponseEntity.ok(departmentRepository.findByCompanyId(companyId));
    }

    @PostMapping
    public ResponseEntity<Department> create(@RequestBody Map<String, Object> body) {
        Long companyId = Long.parseLong(body.get("companyId").toString());
        String name    = body.get("name").toString();
        String desc    = body.containsKey("description") ? body.get("description").toString() : null;

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        if (departmentRepository.existsByNameAndCompanyId(name, companyId)) {
            throw new RuntimeException("Department already exists: " + name);
        }

        Department dept = new Department();
        dept.setName(name);
        dept.setDescription(desc);
        dept.setCompany(company);
        return ResponseEntity.ok(departmentRepository.save(dept));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Department> update(@PathVariable Long id,
                                             @RequestBody Map<String, Object> body) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        if (body.containsKey("name"))        dept.setName(body.get("name").toString());
        if (body.containsKey("description")) dept.setDescription(body.get("description").toString());
        return ResponseEntity.ok(departmentRepository.save(dept));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        departmentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}