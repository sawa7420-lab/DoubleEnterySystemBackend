package com.accounting.repository;

import com.accounting.model.CostCenter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CostCenterRepository extends JpaRepository<CostCenter, Long> {
    List<CostCenter> findByCompanyId(Long companyId);
    List<CostCenter> findByCompanyIdAndActiveTrue(Long companyId);
    Optional<CostCenter> findByCodeAndCompanyId(String code, Long companyId);
    boolean existsByCodeAndCompanyId(String code, Long companyId);
}