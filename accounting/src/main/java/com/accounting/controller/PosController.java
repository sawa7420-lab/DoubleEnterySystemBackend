package com.accounting.controller;

import com.accounting.dto.PosCheckoutRequest;
import com.accounting.dto.PosSaleResponse;
import com.accounting.service.PosService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * POS Controller
 *
 * POST /api/pos/checkout             — complete a POS sale
 * GET  /api/pos/sales?companyId=     — list all POS sales for a company
 * GET  /api/pos/sales/{id}           — get a single POS sale (receipt data)
 */
@RestController
@RequestMapping("/api/pos")
public class PosController {

    private final PosService posService;

    public PosController(PosService posService) {
        this.posService = posService;
    }

    /**
     * Complete a POS sale checkout.
     * Validates cart → reduces inventory → creates journal entries → returns receipt.
     */
    @PostMapping("/checkout")
    public ResponseEntity<PosSaleResponse> checkout(
            @Valid @RequestBody PosCheckoutRequest req) {
        return ResponseEntity.ok(posService.checkout(req));
    }

    /**
     * List all POS sales for a company (most recent first).
     */
    @GetMapping("/sales")
    public ResponseEntity<List<PosSaleResponse>> getSales(
            @RequestParam Long companyId) {
        return ResponseEntity.ok(posService.getSalesByCompany(companyId));
    }

    /**
     * Get a single POS sale by ID — used to render/reprint a receipt.
     */
    @GetMapping("/sales/{id}")
    public ResponseEntity<PosSaleResponse> getSale(@PathVariable Long id) {
        return ResponseEntity.ok(posService.getSaleById(id));
    }
}