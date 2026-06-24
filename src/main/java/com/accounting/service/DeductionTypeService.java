package com.accounting.service;

import com.accounting.model.DeductionType;
import com.accounting.model.Company;
import com.accounting.repository.DeductionTypeRepository;
import com.accounting.repository.CompanyRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DeductionTypeService {

    private final DeductionTypeRepository deductionTypeRepository;
    private final CompanyRepository companyRepository;

    public DeductionTypeService(DeductionTypeRepository deductionTypeRepository,
                                CompanyRepository companyRepository) {
        this.deductionTypeRepository = deductionTypeRepository;
        this.companyRepository = companyRepository;
    }

    public List<DeductionType> getByCompany(Long companyId) {
        return deductionTypeRepository.findByCompanyId(companyId);
    }

    public DeductionType create(Map<String, Object> body) {
        String name = (String) body.get("name");
        String description = (String) body.get("description");
        Long companyId = Long.valueOf(body.get("companyId").toString());

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        DeductionType type = new DeductionType();
        type.setName(name);
        type.setDescription(description);
        type.setCompany(company);

        return deductionTypeRepository.save(type);
    }

    public void delete(Long id) {
        deductionTypeRepository.deleteById(id);
    }
}