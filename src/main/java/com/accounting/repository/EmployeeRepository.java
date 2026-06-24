package com.accounting.repository;

import com.accounting.model.Employee;
import com.accounting.model.EmploymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByCompanyIdOrderByFirstNameAsc(Long companyId);
    List<Employee> findByCompanyIdAndStatusOrderByFirstNameAsc(Long companyId, EmploymentStatus status);
    Optional<Employee> findByEmployeeCodeAndCompanyId(String employeeCode, Long companyId);
    boolean existsByEmployeeCodeAndCompanyId(String employeeCode, Long companyId);
}