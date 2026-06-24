package com.accounting.controller;

import com.accounting.dto.ContractRequest;
import com.accounting.model.EmployeeContract;
import com.accounting.service.ContractService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contracts")
public class ContractController {

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    @GetMapping
    public ResponseEntity<List<EmployeeContract>> getByEmployee(@RequestParam Long employeeId) {
        return ResponseEntity.ok(contractService.getByEmployee(employeeId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeContract> getById(@PathVariable Long id) {
        return ResponseEntity.ok(contractService.getById(id));
    }

    @GetMapping("/active")
    public ResponseEntity<EmployeeContract> getActive(@RequestParam Long employeeId) {
        return ResponseEntity.ok(contractService.getActiveContract(employeeId));
    }

    @PostMapping
    public ResponseEntity<EmployeeContract> create(@Valid @RequestBody ContractRequest req) {
        return ResponseEntity.ok(contractService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeContract> update(@PathVariable Long id,
                                                    @Valid @RequestBody ContractRequest req) {
        return ResponseEntity.ok(contractService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        contractService.delete(id);
        return ResponseEntity.noContent().build();
    }
}