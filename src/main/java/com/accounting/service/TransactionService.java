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

    // ✅ FIX: Inject these so we can look up Project and CostCenter when saving entries
    private final ProjectRepository projectRepository;
    private final CostCenterRepository costCenterRepository;

    public TransactionService(TransactionRepository transactionRepository,
                               TransactionEntryRepository entryRepository,
                               CompanyRepository companyRepository,
                               AccountRepository accountRepository,
                               PosSaleRepository posSaleRepository,
                               SalesPurchaseRepository salesPurchaseRepository,
                               ProjectRepository projectRepository,
                               CostCenterRepository costCenterRepository) {
        this.transactionRepository   = transactionRepository;
        this.entryRepository         = entryRepository;
        this.companyRepository       = companyRepository;
        this.accountRepository       = accountRepository;
        this.posSaleRepository       = posSaleRepository;
        this.salesPurchaseRepository = salesPurchaseRepository;
        this.projectRepository       = projectRepository;
        this.costCenterRepository    = costCenterRepository;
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

        // ✅ FIX: Resolve header-level project and costCenter
        Project     headerProject    = resolveProject(dto.getProjectId());
        CostCenter  headerCostCenter = resolveCostCenter(dto.getCostCenterId());

        Transaction transaction = Transaction.builder()
                .date(dto.getDate())
                .description(dto.getDescription())
                .company(company)
                .project(headerProject)
                .costCenter(headerCostCenter)
                .entries(new ArrayList<>())
                .build();

        Transaction saved = transactionRepository.save(transaction);

        // ✅ FIX: Pass header project/costCenter so entries inherit when not set explicitly
        buildAndSaveEntries(dto.getEntries(), saved, headerProject, headerCostCenter);
        return toDto(transactionRepository.findById(saved.getId()).orElseThrow());
    }

    @Transactional
    public TransactionDto updateTransaction(Long id, TransactionDto dto) {
        validateDoubleEntry(dto);
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        transaction.setDate(dto.getDate());
        transaction.setDescription(dto.getDescription());

        // ✅ FIX: Update header-level project and costCenter on edit too
        Project    headerProject    = resolveProject(dto.getProjectId());
        CostCenter headerCostCenter = resolveCostCenter(dto.getCostCenterId());
        transaction.setProject(headerProject);
        transaction.setCostCenter(headerCostCenter);

        entryRepository.deleteAll(transaction.getEntries());
        transaction.getEntries().clear();

        buildAndSaveEntries(dto.getEntries(), transaction, headerProject, headerCostCenter);
        return toDto(transactionRepository.findById(id).orElseThrow());
    }

    @Transactional
    public void deleteTransaction(Long id) {
        // Unlink any POS sales that reference this transaction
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

    /**
     * ✅ FIX: buildAndSaveEntries now receives the header-level project and costCenter.
     *
     * Priority order for each entry:
     *   1. Entry's own projectId/costCenterId (if sent explicitly per line)
     *   2. Fall back to header-level project/costCenter from TransactionDto
     *
     * This means: if you tag the whole transaction with a projectId, every entry
     * in that transaction is automatically tagged — which is what makes the
     * project report queries (WHERE e.project.id = :projectId) return results.
     */
    private void buildAndSaveEntries(List<TransactionEntryDto> entryDtos,
                                      Transaction transaction,
                                      Project headerProject,
                                      CostCenter headerCostCenter) {
        for (TransactionEntryDto eDto : entryDtos) {
            Account account = accountRepository.findById(eDto.getAccountId())
                    .orElseThrow(() -> new RuntimeException("Account not found: " + eDto.getAccountId()));

            // Entry-level project takes priority; fall back to header
            Project entryProject = eDto.getProjectId() != null
                    ? resolveProject(eDto.getProjectId())
                    : headerProject;

            // Entry-level cost center takes priority; fall back to header
            CostCenter entryCostCenter = eDto.getCostCenterId() != null
                    ? resolveCostCenter(eDto.getCostCenterId())
                    : headerCostCenter;

            TransactionEntry entry = TransactionEntry.builder()
                    .transaction(transaction)
                    .account(account)
                    .debit(eDto.getDebit() != null ? eDto.getDebit() : BigDecimal.ZERO)
                    .credit(eDto.getCredit() != null ? eDto.getCredit() : BigDecimal.ZERO)
                    .description(eDto.getAccountName()) // preserve description if needed
                    .project(entryProject)
                    .costCenter(entryCostCenter)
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
        // ✅ FIX: Return project/costCenter IDs in response so frontend can display them
        if (t.getProject() != null)    dto.setProjectId(t.getProject().getId());
        if (t.getCostCenter() != null) dto.setCostCenterId(t.getCostCenter().getId());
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
        // ✅ FIX: Return project/costCenter IDs per entry in response
        if (e.getProject() != null)    dto.setProjectId(e.getProject().getId());
        if (e.getCostCenter() != null) dto.setCostCenterId(e.getCostCenter().getId());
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

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Project resolveProject(Long projectId) {
        if (projectId == null) return null;
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
    }

    private CostCenter resolveCostCenter(Long costCenterId) {
        if (costCenterId == null) return null;
        return costCenterRepository.findById(costCenterId)
                .orElseThrow(() -> new RuntimeException("Cost center not found: " + costCenterId));
    }
}
