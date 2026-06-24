package com.accounting.controller;

import com.accounting.dto.SPRequest;
import com.accounting.dto.SPResponse;
import com.accounting.service.SalesPurchaseService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sales-purchase")
public class SalesPurchaseController {

    private final SalesPurchaseService service;

    public SalesPurchaseController(SalesPurchaseService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<SPResponse>> getAll(
            @RequestParam Long companyId,
            @RequestParam(required = false) String type) {
        if (type != null && !type.isBlank())
            return ResponseEntity.ok(service.getByType(companyId, type));
        return ResponseEntity.ok(service.getByCompany(companyId));
    }

    @PostMapping
    public ResponseEntity<SPResponse> create(
            @Valid @RequestBody SPRequest req) {
        return ResponseEntity.ok(service.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SPResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SPRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ✅ Fixed — body is optional, handles both empty and with paymentAccountId
    @PatchMapping("/{id}/mark-paid")
    public ResponseEntity<SPResponse> markAsPaid(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> body) {

        Long paymentAccountId = null;

        if (body != null && body.containsKey("paymentAccountId")) {
            Object val = body.get("paymentAccountId");
            if (val != null) {
                try {
                    paymentAccountId = Long.parseLong(val.toString());
                } catch (NumberFormatException ignored) {}
            }
        }

        return ResponseEntity.ok(service.markAsPaid(id, paymentAccountId));
    }
}