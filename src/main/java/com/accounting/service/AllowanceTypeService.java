package com.accounting.service;

import com.accounting.model.AllowanceType;
import com.accounting.model.Company;
import com.accounting.repository.AllowanceTypeRepository;
import com.accounting.repository.CompanyRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AllowanceTypeService {

    private final AllowanceTypeRepository allowanceTypeRepository;
    private final CompanyRepository companyRepository;

    public AllowanceTypeService(AllowanceTypeRepository allowanceTypeRepository,
                                CompanyRepository companyRepository) {
        this.allowanceTypeRepository = allowanceTypeRepository;
        this.companyRepository = companyRepository;
    }

    public List<AllowanceType> getByCompany(Long companyId) {
        return allowanceTypeRepository.findByCompanyId(companyId);
    }

    public AllowanceType create(Map<String, Object> body) {
        String name = (String) body.get("name");
        String description = (String) body.get("description");
        Long companyId = Long.valueOf(body.get("companyId").toString());

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        AllowanceType type = new AllowanceType();
        type.setName(name);
        type.setDescription(description);
        type.setCompany(company);

        return allowanceTypeRepository.save(type);
    }

    public void delete(Long id) {
        allowanceTypeRepository.deleteById(id);
    }
}