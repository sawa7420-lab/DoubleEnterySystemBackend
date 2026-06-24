package com.accounting.repository;

import com.accounting.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCompanyIdOrderByDateDesc(Long companyId);

    @Query("""
        SELECT t FROM Transaction t
        WHERE t.company.id = :companyId
          AND (:fromDate IS NULL OR t.date >= :fromDate)
          AND (:toDate   IS NULL OR t.date <= :toDate)
        ORDER BY t.date DESC
    """)
    List<Transaction> findByCompanyIdAndDateRange(
        @Param("companyId") Long companyId,
        @Param("fromDate")  LocalDate fromDate,
        @Param("toDate")    LocalDate toDate
    );
}