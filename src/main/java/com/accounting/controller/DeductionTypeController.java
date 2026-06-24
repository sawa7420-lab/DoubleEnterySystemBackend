package com.accounting.controller;

import com.accounting.model.DeductionType;
import com.accounting.service.DeductionTypeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/deduction-types")
public class DeductionTypeController {

    private final DeductionTypeService deductionTypeService;

    public DeductionTypeController(DeductionTypeService deductionTypeService) {
        this.deductionTypeService = deductionTypeService;
    }

    @GetMapping
    public ResponseEntity<List<DeductionType>> getAll(@RequestParam Long companyId) {
        return ResponseEntity.ok(deductionTypeService.getByCompany(companyId));
    }

    @PostMapping
    public ResponseEntity<DeductionType> create(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(deductionTypeService.create(body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deductionTypeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}