package com.accounting.repository;

import com.accounting.model.PayrollAccountConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PayrollAccountConfigRepository extends JpaRepository<PayrollAccountConfig, Long> {
    Optional<PayrollAccountConfig> findByCompanyId(Long companyId);
}