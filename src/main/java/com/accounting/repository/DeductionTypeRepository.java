package com.accounting.repository;

import com.accounting.model.DeductionType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeductionTypeRepository extends JpaRepository<DeductionType, Long> {
    List<DeductionType> findByCompanyId(Long companyId);
}