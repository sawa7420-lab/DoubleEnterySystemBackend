package com.accounting.controller;

import com.accounting.dto.CostCenterRequest;
import com.accounting.model.CostCenter;
import com.accounting.service.CostCenterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cost-centers")
public class CostCenterController {

    private final CostCenterService service;

    public CostCenterController(CostCenterService service) {
        this.service = service;
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<CostCenter>> getByCompany(@PathVariable Long companyId) {
        return ResponseEntity.ok(service.getByCompany(companyId));
    }

    @GetMapping("/company/{companyId}/active")
    public ResponseEntity<List<CostCenter>> getActiveByCompany(@PathVariable Long companyId) {
        return ResponseEntity.ok(service.getActiveByCompany(companyId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CostCenter> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<CostCenter> create(@RequestBody CostCenterRequest req) {
        return ResponseEntity.ok(service.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CostCenter> update(@PathVariable Long id,
                                              @RequestBody CostCenterRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}