package com.accounting.repository;

import com.accounting.model.AllowanceType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AllowanceTypeRepository extends JpaRepository<AllowanceType, Long> {
    List<AllowanceType> findByCompanyId(Long companyId);
}