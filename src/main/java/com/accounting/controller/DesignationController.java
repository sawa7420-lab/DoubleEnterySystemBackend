package com.accounting.controller;

import com.accounting.model.Company;
import com.accounting.model.Designation;
import com.accounting.repository.CompanyRepository;
import com.accounting.repository.DesignationRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/designations")
public class DesignationController {

    private final DesignationRepository designationRepository;
    private final CompanyRepository companyRepository;

    public DesignationController(DesignationRepository designationRepository,
                                 CompanyRepository companyRepository) {
        this.designationRepository = designationRepository;
        this.companyRepository     = companyRepository;
    }

    @GetMapping
    public ResponseEntity<List<Designation>> getAll(@RequestParam Long companyId) {
        return ResponseEntity.ok(designationRepository.findByCompanyId(companyId));
    }

    @PostMapping
    public ResponseEntity<Designation> create(@RequestBody Map<String, Object> body) {
        Long companyId = Long.parseLong(body.get("companyId").toString());
        String name    = body.get("name").toString();
        String desc    = body.containsKey("description") ? body.get("description").toString() : null;

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        if (designationRepository.existsByNameAndCompanyId(name, companyId)) {
            throw new RuntimeException("Designation already exists: " + name);
        }

        Designation desig = new Designation();
        desig.setName(name);
        desig.setDescription(desc);
        desig.setCompany(company);
        return ResponseEntity.ok(designationRepository.save(desig));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Designation> update(@PathVariable Long id,
                                              @RequestBody Map<String, Object> body) {
        Designation desig = designationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Designation not found"));
        if (body.containsKey("name"))        desig.setName(body.get("name").toString());
        if (body.containsKey("description")) desig.setDescription(body.get("description").toString());
        return ResponseEntity.ok(designationRepository.save(desig));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        designationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Designation not found"));
        designationRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}