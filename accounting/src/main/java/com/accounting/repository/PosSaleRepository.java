package com.accounting.repository;

import com.accounting.model.PosSale;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PosSaleRepository extends JpaRepository<PosSale, Long> {

    List<PosSale> findByCompanyIdOrderByDateDesc(Long companyId);

    List<PosSale> findByCompanyIdAndDateBetweenOrderByDateDesc(
            Long companyId, LocalDate from, LocalDate to);

    Optional<PosSale> findByInvoiceNumber(String invoiceNumber);

    List<PosSale> findByCompanyIdAndCustomerIdOrderByDateDesc(Long companyId, Long customerId);

    // Used by TransactionService.deleteTransaction to unlink before deleting
    List<PosSale> findByLinkedTransactionId(Long transactionId);
}