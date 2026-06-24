package com.accounting.repository;

import com.accounting.model.Project;
import com.accounting.model.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByCompanyId(Long companyId);
    List<Project> findByCompanyIdAndStatus(Long companyId, ProjectStatus status);
    Optional<Project> findByProjectCodeAndCompanyId(String projectCode, Long companyId);
    boolean existsByProjectCodeAndCompanyId(String projectCode, Long companyId);
}