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

    // ✅ Project Accounting: all entries tagged to a project
    @Query("SELECT e FROM TransactionEntry e " +
           "WHERE e.project.id = :projectId " +
           "ORDER BY e.transaction.date ASC")
    List<TransactionEntry> findByProjectId(@Param("projectId") Long projectId);

    // ✅ Project Accounting: entries tagged to a project within date range
    @Query("SELECT e FROM TransactionEntry e " +
           "WHERE e.project.id = :projectId " +
           "AND e.transaction.date >= :fromDate " +
           "AND e.transaction.date <= :toDate " +
           "ORDER BY e.transaction.date ASC")
    List<TransactionEntry> findByProjectIdAndDateRange(
            @Param("projectId") Long projectId,
            @Param("fromDate")  LocalDate fromDate,
            @Param("toDate")    LocalDate toDate);

    // ✅ Project Accounting: entries tagged to a project + account type (for P&L)
    @Query("SELECT e FROM TransactionEntry e " +
           "WHERE e.project.id = :projectId " +
           "AND e.account.type = :accountType " +
           "AND e.transaction.date >= :fromDate " +
           "AND e.transaction.date <= :toDate")
    List<TransactionEntry> findByProjectIdAndAccountTypeAndDateRange(
            @Param("projectId")   Long projectId,
            @Param("accountType") com.accounting.model.Account.AccountType accountType,
            @Param("fromDate")    LocalDate fromDate,
            @Param("toDate")      LocalDate toDate);

    // ✅ Cost center entries
    @Query("SELECT e FROM TransactionEntry e " +
           "WHERE e.costCenter.id = :costCenterId " +
           "AND e.transaction.date >= :fromDate " +
           "AND e.transaction.date <= :toDate " +
           "ORDER BY e.transaction.date ASC")
    List<TransactionEntry> findByCostCenterIdAndDateRange(
            @Param("costCenterId") Long costCenterId,
            @Param("fromDate")     LocalDate fromDate,
            @Param("toDate")       LocalDate toDate);
}