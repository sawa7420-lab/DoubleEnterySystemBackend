package com.accounting.repository;

import com.accounting.model.PayrollPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PayrollPaymentRepository extends JpaRepository<PayrollPayment, Long> {
    List<PayrollPayment> findByPayrollId(Long payrollId);
    List<PayrollPayment> findByEmployeeIdOrderByPaymentDateDesc(Long employeeId);
    boolean existsByPayrollIdAndEmployeeId(Long payrollId, Long employeeId);
}