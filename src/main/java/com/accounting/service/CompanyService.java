package com.accounting.service;

import com.accounting.dto.CompanyDto;
import com.accounting.model.Company;
import com.accounting.model.User;
import com.accounting.repository.CompanyRepository;
import com.accounting.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    public CompanyService(CompanyRepository companyRepository,
                          UserRepository userRepository) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private boolean isAdmin() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    public List<CompanyDto> getAllCompanies() {
        // ✅ Admin sees ALL companies, User sees only their own
        if (isAdmin()) {
            return companyRepository.findAll()
                    .stream().map(this::toDto).collect(Collectors.toList());
        }
        return companyRepository.findByUserId(getCurrentUser().getId())
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public CompanyDto createCompany(CompanyDto dto) {
        Company company = Company.builder()
                .name(dto.getName())
                .owner(dto.getOwner())
                .user(getCurrentUser())
                .build();
        return toDto(companyRepository.save(company));
    }

    public CompanyDto updateCompany(Long id, CompanyDto dto) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        // ✅ Only admin or owner can update
        if (!isAdmin() && !company.getUser().getId()
                .equals(getCurrentUser().getId())) {
            throw new RuntimeException("Access denied");
        }

        company.setName(dto.getName());
        company.setOwner(dto.getOwner());
        return toDto(companyRepository.save(company));
    }

    public void deleteCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        // ✅ Only admin or owner can delete
        if (!isAdmin() && !company.getUser().getId()
                .equals(getCurrentUser().getId())) {
            throw new RuntimeException("Access denied");
        }

        companyRepository.deleteById(id);
    }

    private CompanyDto toDto(Company c) {
        CompanyDto dto = new CompanyDto();
        dto.setId(c.getId());
        dto.setName(c.getName());
        dto.setOwner(c.getOwner());
        return dto;
    }
}