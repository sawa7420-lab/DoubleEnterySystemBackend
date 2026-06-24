package com.accounting.controller;

import com.accounting.dto.TransactionDto;
import com.accounting.dto.TransactionEntryDto;
import com.accounting.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // ── ONE unified GET — old getTransactions(Long) must NOT exist alongside this ──
    @GetMapping
    public ResponseEntity<List<TransactionDto>> getTransactions(
            @RequestParam Long companyId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        List<TransactionDto> result = (fromDate != null || toDate != null)
                ? transactionService.getTransactionsByCompanyAndDateRange(companyId, fromDate, toDate)
                : transactionService.getTransactionsByCompany(companyId);

        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<TransactionDto> createTransaction(
            @Valid @RequestBody TransactionDto dto) {
        return ResponseEntity.ok(transactionService.createTransaction(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionDto> updateTransaction(
            @PathVariable Long id, @Valid @RequestBody TransactionDto dto) {
        return ResponseEntity.ok(transactionService.updateTransaction(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/entries")
    public ResponseEntity<List<TransactionEntryDto>> getEntries(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getEntriesForTransaction(id));
    }
}