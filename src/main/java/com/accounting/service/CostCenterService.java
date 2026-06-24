package com.accounting.service;

import com.accounting.dto.CostCenterRequest;
import com.accounting.model.CostCenter;
import com.accounting.model.Company;
import com.accounting.repository.CostCenterRepository;
import com.accounting.repository.CompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CostCenterService {

    private final CostCenterRepository costCenterRepository;
    private final CompanyRepository companyRepository;

    public CostCenterService(CostCenterRepository costCenterRepository,
                             CompanyRepository companyRepository) {
        this.costCenterRepository = costCenterRepository;
        this.companyRepository = companyRepository;
    }

    public List<CostCenter> getByCompany(Long companyId) {
        return costCenterRepository.findByCompanyId(companyId);
    }

    public List<CostCenter> getActiveByCompany(Long companyId) {
        return costCenterRepository.findByCompanyIdAndActiveTrue(companyId);
    }

    public CostCenter getById(Long id) {
        return costCenterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cost center not found: " + id));
    }

    @Transactional
    public CostCenter create(CostCenterRequest req) {
        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        if (costCenterRepository.existsByCodeAndCompanyId(req.getCode(), req.getCompanyId())) {
            throw new RuntimeException("Cost center code already exists: " + req.getCode());
        }

        CostCenter cc = new CostCenter();
        cc.setCode(req.getCode());
        cc.setName(req.getName());
        cc.setDescription(req.getDescription());
        cc.setActive(req.isActive());
        cc.setCompany(company);
        return costCenterRepository.save(cc);
    }

    @Transactional
    public CostCenter update(Long id, CostCenterRequest req) {
        CostCenter cc = getById(id);
        cc.setName(req.getName());
        cc.setDescription(req.getDescription());
        cc.setActive(req.isActive());
        return costCenterRepository.save(cc);
    }

    @Transactional
    public void delete(Long id) {
        costCenterRepository.deleteById(id);
    }
}