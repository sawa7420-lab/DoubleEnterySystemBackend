package com.accounting.repository;

import com.accounting.model.Account;
import com.accounting.model.Account.AccountType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByCompanyId(Long companyId);
    List<Account> findByCompanyIdAndType(Long companyId, AccountType type);
    java.util.Optional<Account> findByNameAndCompanyId(String name, Long companyId);
}