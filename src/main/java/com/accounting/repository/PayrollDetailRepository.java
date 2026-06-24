package com.accounting.repository;

import com.accounting.model.PayrollDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PayrollDetailRepository extends JpaRepository<PayrollDetail, Long> {
    List<PayrollDetail> findByPayrollId(Long payrollId);
    Optional<PayrollDetail> findByPayrollIdAndEmployeeId(Long payrollId, Long employeeId);
}