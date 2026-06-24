package com.accounting.controller;

import com.accounting.dto.InventoryMovementResponse;
import com.accounting.dto.ProductStockResponse;
import com.accounting.dto.StockAdjustmentRequest;
import com.accounting.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Inventory Controller
 *
 * GET  /api/inventory/stock?companyId=                 — all products' stock levels
 * GET  /api/inventory/stock/{productId}?companyId=     — single product stock
 * POST /api/inventory/adjust                           — opening stock / purchase / return / adjustment
 * GET  /api/inventory/movements?companyId=             — all inventory movements
 * GET  /api/inventory/movements/{productId}?companyId= — movements for one product
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/stock")
    public ResponseEntity<List<ProductStockResponse>> getAllStock(
            @RequestParam Long companyId) {
        return ResponseEntity.ok(inventoryService.getStockByCompany(companyId));
    }

    @GetMapping("/stock/{productId}")
    public ResponseEntity<ProductStockResponse> getProductStock(
            @PathVariable Long productId,
            @RequestParam Long companyId) {
        return ResponseEntity.ok(inventoryService.getStockByProduct(productId, companyId));
    }

    /**
     * Adjust stock manually — used for:
     *   OPENING   : set initial stock when going live
     *   PURCHASE  : receive goods from a vendor
     *   RETURN    : customer returns goods (positive quantity)
     *   ADJUSTMENT: write-off, damage, count correction (positive or negative)
     *
     * NOTE: SALE type is blocked here — it's handled automatically by POS checkout.
     */
    @PostMapping("/adjust")
    public ResponseEntity<InventoryMovementResponse> adjustStock(
            @Valid @RequestBody StockAdjustmentRequest req) {
        return ResponseEntity.ok(inventoryService.adjustStock(req));
    }

    @GetMapping("/movements")
    public ResponseEntity<List<InventoryMovementResponse>> getMovements(
            @RequestParam Long companyId) {
        return ResponseEntity.ok(inventoryService.getMovementsByCompany(companyId));
    }

    @GetMapping("/movements/{productId}")
    public ResponseEntity<List<InventoryMovementResponse>> getProductMovements(
            @PathVariable Long productId,
            @RequestParam Long companyId) {
        return ResponseEntity.ok(inventoryService.getMovementsByProduct(productId, companyId));
    }
}