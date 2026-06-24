package com.accounting.repository;
 
import com.accounting.model.SalesPurchaseTransaction;
import com.accounting.model.SalesPurchaseTransaction.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
 
public interface SalesPurchaseRepository extends JpaRepository<SalesPurchaseTransaction, Long> {
    List<SalesPurchaseTransaction> findByCompanyIdOrderByDateDesc(Long companyId);
    List<SalesPurchaseTransaction> findByCompanyIdAndTransactionTypeOrderByDateDesc(Long companyId, TransactionType type);
    java.util.Optional<SalesPurchaseTransaction> findByLinkedTransactionId(Long transactionId);
}