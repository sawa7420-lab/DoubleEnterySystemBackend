package com.accounting.repository;

import com.accounting.model.Designation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DesignationRepository extends JpaRepository<Designation, Long> {
    List<Designation> findByCompanyId(Long companyId);
    boolean existsByNameAndCompanyId(String name, Long companyId);
}