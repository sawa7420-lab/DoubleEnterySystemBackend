package com.accounting.service;

import com.accounting.dto.ContractRequest;
import com.accounting.model.*;
import com.accounting.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContractService {

    private final EmployeeContractRepository contractRepository;
    private final EmployeeRepository employeeRepository;
    private final AllowanceTypeRepository allowanceTypeRepository;
    private final DeductionTypeRepository deductionTypeRepository;

    public ContractService(EmployeeContractRepository contractRepository,
                           EmployeeRepository employeeRepository,
                           AllowanceTypeRepository allowanceTypeRepository,
                           DeductionTypeRepository deductionTypeRepository) {
        this.contractRepository      = contractRepository;
        this.employeeRepository      = employeeRepository;
        this.allowanceTypeRepository = allowanceTypeRepository;
        this.deductionTypeRepository = deductionTypeRepository;
    }

    public List<EmployeeContract> getByEmployee(Long employeeId) {
        return contractRepository.findByEmployeeId(employeeId);
    }

    public EmployeeContract getById(Long id) {
        return contractRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contract not found: " + id));
    }

    public EmployeeContract getActiveContract(Long employeeId) {
        return contractRepository
                .findFirstByEmployeeIdAndStatusOrderByStartDateDesc(employeeId, ContractStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("No active contract for employee: " + employeeId));
    }

    @Transactional
    public EmployeeContract create(ContractRequest req) {
        Employee employee = employeeRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found: " + req.getEmployeeId()));

        EmployeeContract contract = new EmployeeContract();
        mapFields(contract, req, employee);
        return contractRepository.save(contract);
    }

    @Transactional
    public EmployeeContract update(Long id, ContractRequest req) {
        EmployeeContract contract = getById(id);
        Employee employee = employeeRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        contract.getAllowances().clear();
        contract.getDeductions().clear();
        mapFields(contract, req, employee);
        return contractRepository.save(contract);
    }

    @Transactional
    public void delete(Long id) {
        getById(id);
        contractRepository.deleteById(id);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private void mapFields(EmployeeContract contract, ContractRequest req, Employee employee) {
        contract.setEmployee(employee);
        contract.setBasicSalary(req.getBasicSalary());
        contract.setStartDate(req.getStartDate());
        contract.setEndDate(req.getEndDate());
        contract.setNotes(req.getNotes());

        if (req.getStatus() != null && !req.getStatus().isBlank()) {
            contract.setStatus(ContractStatus.valueOf(req.getStatus().toUpperCase()));
        }

        if (req.getAllowances() != null) {
            for (ContractRequest.ContractAllowanceItem item : req.getAllowances()) {
                AllowanceType at = allowanceTypeRepository.findById(item.getAllowanceTypeId())
                        .orElseThrow(() -> new RuntimeException("AllowanceType not found: " + item.getAllowanceTypeId()));
                EmployeeContractAllowance eca = new EmployeeContractAllowance();
                eca.setContract(contract);
                eca.setAllowanceType(at);
                eca.setAmount(item.getAmount());
                contract.getAllowances().add(eca);
            }
        }

        if (req.getDeductions() != null) {
            for (ContractRequest.ContractDeductionItem item : req.getDeductions()) {
                DeductionType dt = deductionTypeRepository.findById(item.getDeductionTypeId())
                        .orElseThrow(() -> new RuntimeException("DeductionType not found: " + item.getDeductionTypeId()));
                EmployeeContractDeduction ecd = new EmployeeContractDeduction();
                ecd.setContract(contract);
                ecd.setDeductionType(dt);
                ecd.setAmount(item.getAmount());
                contract.getDeductions().add(ecd);
            }
        }
    }
}