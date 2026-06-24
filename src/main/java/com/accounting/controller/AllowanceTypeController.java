package com.accounting.controller;

import com.accounting.model.AllowanceType;
import com.accounting.service.AllowanceTypeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/allowance-types")
public class AllowanceTypeController {

    private final AllowanceTypeService allowanceTypeService;

    public AllowanceTypeController(AllowanceTypeService allowanceTypeService) {
        this.allowanceTypeService = allowanceTypeService;
    }

    @GetMapping
    public ResponseEntity<List<AllowanceType>> getAll(@RequestParam Long companyId) {
        return ResponseEntity.ok(allowanceTypeService.getByCompany(companyId));
    }

    @PostMapping
    public ResponseEntity<AllowanceType> create(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(allowanceTypeService.create(body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        allowanceTypeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}