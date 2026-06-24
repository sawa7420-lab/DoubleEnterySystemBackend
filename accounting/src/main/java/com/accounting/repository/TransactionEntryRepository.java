package com.accounting.repository;

import com.accounting.model.TransactionEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface TransactionEntryRepository extends JpaRepository<TransactionEntry, Long> {

    List<TransactionEntry> findByTransactionId(Long transactionId);

    List<TransactionEntry> findByAccountId(Long accountId);

    // ✅ Only called when BOTH dates are provided — no null checks needed
    @Query("SELECT e FROM TransactionEntry e " +
           "WHERE e.account.id = :accountId " +
           "AND e.transaction.date >= :fromDate " +
           "AND e.transaction.date <= :toDate " +
           "ORDER BY e.transaction.date ASC")
    List<TransactionEntry> findByAccountIdAndDateRange(
            @Param("accountId") Long accountId,
            @Param("fromDate")  LocalDate fromDate,
            @Param("toDate")    LocalDate toDate);

    // ✅ For balance sheet — filter all entries of a company by date
    @Query("SELECT e FROM TransactionEntry e " +
           "WHERE e.account.company.id = :companyId " +
           "AND e.transaction.date >= :fromDate " +
           "AND e.transaction.date <= :toDate")
    List<TransactionEntry> findByCompanyIdAndDateRange(
            @Param("companyId") Long companyId,
            @Param("fromDate")  LocalDate fromDate,
            @Param("toDate")    LocalDate toDate);
}