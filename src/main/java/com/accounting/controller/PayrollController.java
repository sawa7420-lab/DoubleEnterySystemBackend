package com.accounting.controller;

import com.accounting.dto.PayrollGenerateRequest;
import com.accounting.dto.PayrollPaymentRequest;
import com.accounting.model.Payroll;
import com.accounting.model.PayrollPayment;
import com.accounting.service.PayrollPaymentService;
import com.accounting.service.PayrollService;
import com.accounting.service.PayrollService.PayrollAccountConfigDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    private final PayrollService payrollService;
    private final PayrollPaymentService paymentService;

    public PayrollController(PayrollService payrollService,
                             PayrollPaymentService paymentService) {
        this.payrollService = payrollService;
        this.paymentService = paymentService;
    }

    // ── Payroll runs ─────────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<Payroll>> getAll(@RequestParam Long companyId) {
        return ResponseEntity.ok(payrollService.getByCompany(companyId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payroll> getById(@PathVariable Long id) {
        return ResponseEntity.ok(payrollService.getById(id));
    }

    @PostMapping("/generate")
    public ResponseEntity<Payroll> generate(@Valid @RequestBody PayrollGenerateRequest req) {
        return ResponseEntity.ok(payrollService.generate(req));
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<Payroll> approve(@PathVariable Long id) {
        return ResponseEntity.ok(payrollService.approve(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        payrollService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ── Payments ─────────────────────────────────────────────────────────────

    @GetMapping("/{id}/payments")
    public ResponseEntity<List<PayrollPayment>> getPayments(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getByPayroll(id));
    }

    @PostMapping("/pay")
    public ResponseEntity<List<PayrollPayment>> pay(@Valid @RequestBody PayrollPaymentRequest req) {
        return ResponseEntity.ok(paymentService.processPayment(req));
    }

    @GetMapping("/employee/{employeeId}/payments")
    public ResponseEntity<List<PayrollPayment>> getEmployeePayments(@PathVariable Long employeeId) {
        return ResponseEntity.ok(paymentService.getByEmployee(employeeId));
    }

    // ── Account config ───────────────────────────────────────────────────────

    @GetMapping("/account-config")
    public ResponseEntity<PayrollAccountConfigDto> getAccountConfig(@RequestParam Long companyId) {
        return payrollService.getAccountConfig(companyId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping("/account-config")
    public ResponseEntity<PayrollAccountConfigDto> saveAccountConfig(
            @RequestParam Long companyId,
            @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(payrollService.saveAccountConfig(companyId, body));
    }
}