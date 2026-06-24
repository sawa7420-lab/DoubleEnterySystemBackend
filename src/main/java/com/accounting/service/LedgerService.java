package com.accounting.service;

import com.accounting.dto.BalanceSheetDto;
import com.accounting.dto.LedgerEntryDto;
import com.accounting.model.Account;
import com.accounting.model.Account.AccountType;
import com.accounting.model.TransactionEntry;
import com.accounting.repository.AccountRepository;
import com.accounting.repository.SalesPurchaseRepository;
import com.accounting.repository.TransactionEntryRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LedgerService {

    private final AccountRepository accountRepository;
    private final TransactionEntryRepository entryRepository;
    private final SalesPurchaseRepository spRepository;

    public LedgerService(AccountRepository accountRepository,
                         TransactionEntryRepository entryRepository,
                         SalesPurchaseRepository spRepository) {
        this.accountRepository = accountRepository;
        this.entryRepository   = entryRepository;
        this.spRepository      = spRepository;
    }

    public List<LedgerEntryDto> getLedgerForAccount(Long accountId, LocalDate fromDate, LocalDate toDate) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        List<TransactionEntry> entries = fetchEntries(accountId, fromDate, toDate);

        entries = entries.stream()
                .sorted(Comparator.comparing(e -> e.getTransaction().getDate()))
                .collect(Collectors.toList());

        List<LedgerEntryDto> ledger = new ArrayList<>();
        BigDecimal runningBalance = BigDecimal.ZERO;
        boolean debitNormal = isDebitNormal(account.getType());

        for (TransactionEntry entry : entries) {
            BigDecimal debit  = entry.getDebit()  != null ? entry.getDebit()  : BigDecimal.ZERO;
            BigDecimal credit = entry.getCredit() != null ? entry.getCredit() : BigDecimal.ZERO;

            if (debitNormal) {
                runningBalance = runningBalance.add(debit).subtract(credit);
            } else {
                runningBalance = runningBalance.add(credit).subtract(debit);
            }

            String paymentStatus = spRepository
                    .findByLinkedTransactionId(entry.getTransaction().getId())
                    .map(sp -> sp.getPaymentStatus().name())
                    .orElse(null);

            LedgerEntryDto dto = new LedgerEntryDto();
            dto.setTransactionId(entry.getTransaction().getId());
            dto.setDate(entry.getTransaction().getDate());
            dto.setDescription(entry.getTransaction().getDescription());
            dto.setDebit(debit);
            dto.setCredit(credit);
            dto.setBalance(runningBalance);
            dto.setPaymentStatus(paymentStatus);
            ledger.add(dto);
        }
        return ledger;
    }

    public BalanceSheetDto getBalanceSheet(Long companyId, LocalDate fromDate, LocalDate toDate) {

        List<Account> allAccounts = accountRepository.findByCompanyId(companyId);

        List<BalanceSheetDto.AccountBalanceDto> assets      = new ArrayList<>();
        List<BalanceSheetDto.AccountBalanceDto> liabilities = new ArrayList<>();
        List<BalanceSheetDto.AccountBalanceDto> equity      = new ArrayList<>();
        BigDecimal totalRevenue  = BigDecimal.ZERO;
        BigDecimal totalExpenses = BigDecimal.ZERO;

        for (Account account : allAccounts) {

            // rawBalance = total debits minus total credits for this account
            // Positive = debit-heavy (natural for ASSET, EXPENSE)
            // Negative = credit-heavy (natural for LIABILITY, EQUITY, REVENUE)
            BigDecimal raw = rawBalance(account, fromDate, toDate);

            AccountType type = account.getType();

            if (type == AccountType.ASSET) {
                // Assets are debit-normal: positive raw = asset has value
                if (raw.compareTo(BigDecimal.ZERO) != 0) {
                    assets.add(buildDto(account, raw));
                }
            } else if (type == AccountType.LIABILITY) {
                // Liabilities are credit-normal: negate so they show as positive
                BigDecimal liabBalance = raw.negate();
                if (liabBalance.compareTo(BigDecimal.ZERO) != 0) {
                    liabilities.add(buildDto(account, liabBalance));
                }
            } else if (type == AccountType.EQUITY) {
                // Equity is credit-normal: negate so it shows as positive
                BigDecimal eqBalance = raw.negate();
                if (eqBalance.compareTo(BigDecimal.ZERO) != 0) {
                    equity.add(buildDto(account, eqBalance));
                }
            } else if (type == AccountType.REVENUE) {
                // Revenue is credit-normal: negate so it is a positive number
                totalRevenue = totalRevenue.add(raw.negate());
            } else if (type == AccountType.EXPENSE) {
                // Expenses are debit-normal: raw is already positive
                totalExpenses = totalExpenses.add(raw);
            }
        }

        // Net Income = Revenue - Expenses
        BigDecimal netIncome = totalRevenue.subtract(totalExpenses);
        if (netIncome.compareTo(BigDecimal.ZERO) != 0) {
            BalanceSheetDto.AccountBalanceDto ni = new BalanceSheetDto.AccountBalanceDto();
            ni.setAccountId(0L);
            ni.setAccountName("Net Income (Current Period)");
            ni.setBalance(netIncome);
            equity.add(ni);
        }

        BigDecimal totalAssets      = sum(assets);
        BigDecimal totalLiabilities = sum(liabilities);
        BigDecimal totalEquity      = sum(equity);
        BigDecimal totalLE          = totalLiabilities.add(totalEquity);

        BalanceSheetDto dto = new BalanceSheetDto();
        dto.setAssets(assets);
        dto.setLiabilities(liabilities);
        dto.setEquity(equity);
        dto.setTotalAssets(totalAssets);
        dto.setTotalLiabilities(totalLiabilities);
        dto.setTotalEquity(totalEquity);
        dto.setNetIncome(netIncome);
        dto.setTotalRevenue(totalRevenue);
        dto.setTotalExpenses(totalExpenses);
        dto.setTotalLiabilitiesAndEquity(totalLE);
        dto.setBalanced(totalAssets.compareTo(totalLE) == 0);
        return dto;
    }

    public BalanceSheetDto getBalanceSheet(Long companyId) {
        return getBalanceSheet(companyId, null, null);
    }

    // Returns DR_total - CR_total for all entries of this account.
    // Positive = debit-heavy, Negative = credit-heavy.
    private BigDecimal rawBalance(Account account, LocalDate fromDate, LocalDate toDate) {
        List<TransactionEntry> entries = fetchEntries(account.getId(), fromDate, toDate);
        BigDecimal dr = BigDecimal.ZERO;
        BigDecimal cr = BigDecimal.ZERO;
        for (TransactionEntry e : entries) {
            dr = dr.add(e.getDebit()  != null ? e.getDebit()  : BigDecimal.ZERO);
            cr = cr.add(e.getCredit() != null ? e.getCredit() : BigDecimal.ZERO);
        }
        return dr.subtract(cr);
    }

    private List<TransactionEntry> fetchEntries(Long accountId, LocalDate fromDate, LocalDate toDate) {
        if (fromDate != null && toDate != null) {
            return entryRepository.findByAccountIdAndDateRange(accountId, fromDate, toDate);
        }
        if (fromDate != null) {
            return entryRepository.findByAccountIdAndDateRange(accountId, fromDate, LocalDate.now());
        }
        if (toDate != null) {
            return entryRepository.findByAccountIdAndDateRange(accountId, LocalDate.of(2000, 1, 1), toDate);
        }
        return entryRepository.findByAccountId(accountId);
    }

    private BalanceSheetDto.AccountBalanceDto buildDto(Account a, BigDecimal balance) {
        BalanceSheetDto.AccountBalanceDto d = new BalanceSheetDto.AccountBalanceDto();
        d.setAccountId(a.getId());
        d.setAccountName(a.getName());
        d.setBalance(balance);
        return d;
    }

    private boolean isDebitNormal(AccountType type) {
        return type == AccountType.ASSET || type == AccountType.EXPENSE;
    }

    private BigDecimal sum(List<BalanceSheetDto.AccountBalanceDto> list) {
        return list.stream()
                .map(BalanceSheetDto.AccountBalanceDto::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}