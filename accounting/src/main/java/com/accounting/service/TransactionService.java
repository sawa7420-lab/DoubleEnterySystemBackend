package com.accounting.service;

import com.accounting.dto.TransactionDto;
import com.accounting.dto.TransactionEntryDto;
import com.accounting.model.*;
import com.accounting.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDate;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionEntryRepository entryRepository;
    private final CompanyRepository companyRepository;
    private final AccountRepository accountRepository;
    private final PosSaleRepository posSaleRepository;
    private final SalesPurchaseRepository salesPurchaseRepository;

    public TransactionService(TransactionRepository transactionRepository,
                               TransactionEntryRepository entryRepository,
                               CompanyRepository companyRepository,
                               AccountRepository accountRepository,
                               PosSaleRepository posSaleRepository,
                               SalesPurchaseRepository salesPurchaseRepository) {
        this.transactionRepository   = transactionRepository;
        this.entryRepository         = entryRepository;
        this.companyRepository       = companyRepository;
        this.accountRepository       = accountRepository;
        this.posSaleRepository       = posSaleRepository;
        this.salesPurchaseRepository = salesPurchaseRepository;
    }

    public List<TransactionDto> getTransactionsByCompany(Long companyId) {
        return transactionRepository.findByCompanyIdOrderByDateDesc(companyId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public TransactionDto createTransaction(TransactionDto dto) {
        validateDoubleEntry(dto);
        Company company = companyRepository.findById(dto.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        Transaction transaction = Transaction.builder()
                .date(dto.getDate())
                .description(dto.getDescription())
                .company(company)
                .entries(new ArrayList<>())
                .build();

        Transaction saved = transactionRepository.save(transaction);
        buildAndSaveEntries(dto.getEntries(), saved);
        return toDto(transactionRepository.findById(saved.getId()).orElseThrow());
    }

    @Transactional
    public TransactionDto updateTransaction(Long id, TransactionDto dto) {
        validateDoubleEntry(dto);
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        transaction.setDate(dto.getDate());
        transaction.setDescription(dto.getDescription());

        entryRepository.deleteAll(transaction.getEntries());
        transaction.getEntries().clear();

        buildAndSaveEntries(dto.getEntries(), transaction);
        return toDto(transactionRepository.findById(id).orElseThrow());
    }

    @Transactional
    public void deleteTransaction(Long id) {
        // Unlink any POS sales that reference this transaction
        // (pos_sales.transaction_id FK would block the delete otherwise)
        List<PosSale> linkedPosSales = posSaleRepository.findByLinkedTransactionId(id);
        for (PosSale posSale : linkedPosSales) {
            posSale.setLinkedTransaction(null);
            posSaleRepository.save(posSale);
        }

        // Unlink any Sales/Purchase transactions that reference this transaction
        salesPurchaseRepository.findByLinkedTransactionId(id).ifPresent(sp -> {
            sp.setLinkedTransaction(null);
            salesPurchaseRepository.save(sp);
        });

        transactionRepository.deleteById(id);
    }

    public List<TransactionEntryDto> getEntriesForTransaction(Long transactionId) {
        return entryRepository.findByTransactionId(transactionId)
                .stream().map(this::toEntryDto).collect(Collectors.toList());
    }

    private void validateDoubleEntry(TransactionDto dto) {
        BigDecimal totalDebit = dto.getEntries().stream()
                .map(e -> e.getDebit() != null ? e.getDebit() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCredit = dto.getEntries().stream()
                .map(e -> e.getCredit() != null ? e.getCredit() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new IllegalArgumentException(
                "Double-entry violation: Total Debit (" + totalDebit +
                ") != Total Credit (" + totalCredit + ")");
        }
        if (totalDebit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amounts must be greater than zero");
        }
    }

    private void buildAndSaveEntries(List<TransactionEntryDto> entryDtos, Transaction transaction) {
        for (TransactionEntryDto eDto : entryDtos) {
            Account account = accountRepository.findById(eDto.getAccountId())
                    .orElseThrow(() -> new RuntimeException("Account not found: " + eDto.getAccountId()));
            TransactionEntry entry = TransactionEntry.builder()
                    .transaction(transaction)
                    .account(account)
                    .debit(eDto.getDebit() != null ? eDto.getDebit() : BigDecimal.ZERO)
                    .credit(eDto.getCredit() != null ? eDto.getCredit() : BigDecimal.ZERO)
                    .build();
            entryRepository.save(entry);
        }
    }

    private TransactionDto toDto(Transaction t) {
        TransactionDto dto = new TransactionDto();
        dto.setId(t.getId());
        dto.setDate(t.getDate());
        dto.setDescription(t.getDescription());
        dto.setCompanyId(t.getCompany().getId());
        dto.setEntries(t.getEntries().stream().map(this::toEntryDto).collect(Collectors.toList()));
        return dto;
    }

    private TransactionEntryDto toEntryDto(TransactionEntry e) {
        TransactionEntryDto dto = new TransactionEntryDto();
        dto.setId(e.getId());
        dto.setAccountId(e.getAccount().getId());
        dto.setAccountName(e.getAccount().getName());
        dto.setAccountType(e.getAccount().getType().name());
        dto.setDebit(e.getDebit());
        dto.setCredit(e.getCredit());
        return dto;
    }

    public List<TransactionDto> getTransactionsByCompanyAndDateRange(
            Long companyId, LocalDate fromDate, LocalDate toDate) {
        return transactionRepository
                .findByCompanyIdAndDateRange(companyId, fromDate, toDate)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}