package com.accounting.service;

import com.accounting.dto.ProfitLossDto;
import com.accounting.model.Account;
import com.accounting.model.Account.AccountType;
import com.accounting.model.TransactionEntry;
import com.accounting.repository.AccountRepository;
import com.accounting.repository.TransactionEntryRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProfitLossService {

    private final AccountRepository accountRepository;
    private final TransactionEntryRepository entryRepository;

    public ProfitLossService(AccountRepository accountRepository,
                             TransactionEntryRepository entryRepository) {
        this.accountRepository = accountRepository;
        this.entryRepository   = entryRepository;
    }

    /**
     * Build a Profit & Loss statement for the given company and optional date range.
     * Revenue accounts are credit-normal  → negate rawBalance to get a positive number.
     * Expense accounts are debit-normal   → rawBalance is already positive.
     */
    public ProfitLossDto getProfitLoss(Long companyId, LocalDate fromDate, LocalDate toDate) {

        List<Account> allAccounts = accountRepository.findByCompanyId(companyId);

        List<ProfitLossDto.AccountBalanceDto> revenues = new ArrayList<>();
        List<ProfitLossDto.AccountBalanceDto> expenses = new ArrayList<>();

        BigDecimal totalRevenue  = BigDecimal.ZERO;
        BigDecimal totalExpenses = BigDecimal.ZERO;

        for (Account account : allAccounts) {

            AccountType type = account.getType();

            if (type != AccountType.REVENUE && type != AccountType.EXPENSE) {
                continue;   // P&L only touches REVENUE and EXPENSE accounts
            }

            BigDecimal raw = rawBalance(account, fromDate, toDate);

            if (type == AccountType.REVENUE) {
                // Credit-normal: negate so the value is shown as a positive amount
                BigDecimal amount = raw.negate();
                if (amount.compareTo(BigDecimal.ZERO) != 0) {
                    revenues.add(buildDto(account, amount));
                    totalRevenue = totalRevenue.add(amount);
                }
            } else {
                // EXPENSE — debit-normal: raw is already positive
                if (raw.compareTo(BigDecimal.ZERO) != 0) {
                    expenses.add(buildDto(account, raw));
                    totalExpenses = totalExpenses.add(raw);
                }
            }
        }

        BigDecimal netProfit = totalRevenue.subtract(totalExpenses);

        ProfitLossDto dto = new ProfitLossDto();
        dto.setRevenues(revenues);
        dto.setExpenses(expenses);
        dto.setTotalRevenue(totalRevenue);
        dto.setTotalExpenses(totalExpenses);
        dto.setGrossProfit(netProfit);   // For simplicity grossProfit == netProfit (no COGS split)
        dto.setNetProfit(netProfit);
        dto.setProfitable(netProfit.compareTo(BigDecimal.ZERO) >= 0);
        return dto;
    }

    /** Convenience overload with no date filter (all-time). */
    public ProfitLossDto getProfitLoss(Long companyId) {
        return getProfitLoss(companyId, null, null);
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    /**
     * Returns total debits minus total credits for every entry of this account
     * within the requested date range.
     * Positive  = debit-heavy  (natural for ASSET / EXPENSE)
     * Negative  = credit-heavy (natural for LIABILITY / EQUITY / REVENUE)
     */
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
            return entryRepository.findByAccountIdAndDateRange(
                    accountId, LocalDate.of(2000, 1, 1), toDate);
        }
        return entryRepository.findByAccountId(accountId);
    }

    private ProfitLossDto.AccountBalanceDto buildDto(Account account, BigDecimal amount) {
        ProfitLossDto.AccountBalanceDto d = new ProfitLossDto.AccountBalanceDto();
        d.setAccountId(account.getId());
        d.setAccountName(account.getName());
        d.setAmount(amount);
        return d;
    }
}