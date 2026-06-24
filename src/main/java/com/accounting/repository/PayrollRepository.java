package com.accounting.repository;

import com.accounting.model.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {
    List<Payroll> findByCompanyIdOrderByPayYearDescPayMonthDesc(Long companyId);
    Optional<Payroll> findByCompanyIdAndPayMonthAndPayYear(Long companyId, Integer month, Integer year);
}