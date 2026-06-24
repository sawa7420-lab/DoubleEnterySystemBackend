package com.accounting.controller;

import com.accounting.dto.ProfitLossDto;
import com.accounting.service.ProfitLossService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
public class ProfitLossController {

    private final ProfitLossService profitLossService;

    public ProfitLossController(ProfitLossService profitLossService) {
        this.profitLossService = profitLossService;
    }

    /**
     * GET /api/profit-loss?companyId=1&fromDate=2024-01-01&toDate=2024-12-31
     *
     * Both fromDate and toDate are optional.
     * When omitted, the report covers all recorded transactions.
     */
    @GetMapping("/profit-loss")
    public ResponseEntity<ProfitLossDto> getProfitLoss(
            @RequestParam Long companyId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        return ResponseEntity.ok(
                profitLossService.getProfitLoss(companyId, fromDate, toDate));
    }
}