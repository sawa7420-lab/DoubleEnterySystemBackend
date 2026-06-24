package com.accounting.repository;

import com.accounting.model.ContractStatus;
import com.accounting.model.EmployeeContract;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EmployeeContractRepository extends JpaRepository<EmployeeContract, Long> {
    List<EmployeeContract> findByEmployeeId(Long employeeId);
    Optional<EmployeeContract> findFirstByEmployeeIdAndStatusOrderByStartDateDesc(Long employeeId, ContractStatus status);
    List<EmployeeContract> findByEmployeeCompanyId(Long companyId);
}