package com.accounting.service;

import com.accounting.dto.PayrollGenerateRequest;
import com.accounting.model.*;
import com.accounting.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeContractRepository contractRepository;
    private final CompanyRepository companyRepository;
    private final PayrollCalculationService calculationService;
    private final PayrollAccountConfigRepository accountConfigRepository;
    private final AccountRepository accountRepository;

    public PayrollService(PayrollRepository payrollRepository,
                          EmployeeRepository employeeRepository,
                          EmployeeContractRepository contractRepository,
                          CompanyRepository companyRepository,
                          PayrollCalculationService calculationService,
                          PayrollAccountConfigRepository accountConfigRepository,
                          AccountRepository accountRepository) {
        this.payrollRepository        = payrollRepository;
        this.employeeRepository       = employeeRepository;
        this.contractRepository       = contractRepository;
        this.companyRepository        = companyRepository;
        this.calculationService       = calculationService;
        this.accountConfigRepository  = accountConfigRepository;
        this.accountRepository        = accountRepository;
    }

    // ── Existing payroll methods (unchanged) ─────────────────────────────────

    public List<Payroll> getByCompany(Long companyId) {
        return payrollRepository.findByCompanyIdOrderByPayYearDescPayMonthDesc(companyId);
    }

    public Payroll getById(Long id) {
        return payrollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payroll not found: " + id));
    }

    @Transactional
    public Payroll generate(PayrollGenerateRequest req) {
        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        payrollRepository.findByCompanyIdAndPayMonthAndPayYear(
                req.getCompanyId(), req.getMonth(), req.getYear())
                .ifPresent(existing -> {
                    throw new RuntimeException(
                            "Payroll already generated for "
                            + Month.of(req.getMonth()).name() + " " + req.getYear()
                            + ". Delete it first to regenerate.");
                });

        String period = Month.of(req.getMonth()).name() + " " + req.getYear();

        Payroll payroll = new Payroll();
        payroll.setCompany(company);
        payroll.setPayMonth(req.getMonth());
        payroll.setPayYear(req.getYear());
        payroll.setPayPeriod(period);
        payroll.setGeneratedDate(LocalDate.now());
        payroll.setStatus(PayrollStatus.GENERATED);
        payroll.setNotes(req.getNotes());

        Payroll saved = payrollRepository.save(payroll);

        List<Employee> employees = employeeRepository
                .findByCompanyIdAndStatusOrderByFirstNameAsc(req.getCompanyId(), EmploymentStatus.ACTIVE);

        BigDecimal totalGross = BigDecimal.ZERO;
        BigDecimal totalDed   = BigDecimal.ZERO;
        BigDecimal totalNet   = BigDecimal.ZERO;

        List<PayrollDetail> details = new ArrayList<>();

        for (Employee emp : employees) {
            EmployeeContract contract = contractRepository
                    .findFirstByEmployeeIdAndStatusOrderByStartDateDesc(emp.getId(), ContractStatus.ACTIVE)
                    .orElse(null);

            if (contract == null) continue;

            PayrollDetail detail = calculationService.calculate(
                    saved, emp, contract, req.getMonth(), req.getYear());
            detail.setPayroll(saved);
            details.add(detail);

            totalGross = totalGross.add(detail.getGrossSalary());
            totalDed   = totalDed.add(detail.getTotalDeductions());
            totalNet   = totalNet.add(detail.getNetSalary());
        }

        saved.setDetails(details);
        saved.setTotalGrossSalary(totalGross);
        saved.setTotalDeductions(totalDed);
        saved.setTotalNetSalary(totalNet);

        return payrollRepository.save(saved);
    }

    @Transactional
    public Payroll approve(Long id) {
        Payroll payroll = getById(id);
        if (payroll.getStatus() != PayrollStatus.GENERATED) {
            throw new RuntimeException("Only GENERATED payrolls can be approved");
        }
        payroll.setStatus(PayrollStatus.APPROVED);
        return payrollRepository.save(payroll);
    }

    @Transactional
    public void delete(Long id) {
        Payroll payroll = getById(id);
        if (payroll.getStatus() == PayrollStatus.PAID) {
            throw new RuntimeException("Cannot delete a PAID payroll");
        }
        payrollRepository.deleteById(id);
    }

    // ── Account config ───────────────────────────────────────────────────────

    /** Flat DTO — no entity references, safe for Jackson serialization */
    public static class AccountRef {
        public Long   id;
        public String name;
        public String type;
        public AccountRef() {}
        public AccountRef(Account a) {
            if (a == null) return;
            this.id   = a.getId();
            this.name = a.getName();
            this.type = a.getType() != null ? a.getType().name() : null;
        }
    }

    public static class PayrollAccountConfigDto {
        public Long       id;
        public AccountRef salaryExpenseAccount;
        public AccountRef salaryPayableAccount;
        public AccountRef bankCashAccount;
    }

    private PayrollAccountConfigDto toConfigDto(PayrollAccountConfig c) {
        PayrollAccountConfigDto dto = new PayrollAccountConfigDto();
        dto.id                   = c.getId();
        dto.salaryExpenseAccount = new AccountRef(c.getSalaryExpenseAccount());
        dto.salaryPayableAccount = new AccountRef(c.getSalaryPayableAccount());
        dto.bankCashAccount      = new AccountRef(c.getBankCashAccount());
        return dto;
    }

    public Optional<PayrollAccountConfigDto> getAccountConfig(Long companyId) {
        return accountConfigRepository.findByCompanyId(companyId).map(this::toConfigDto);
    }

    @Transactional
    public PayrollAccountConfigDto saveAccountConfig(Long companyId, Map<String, Object> body) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        PayrollAccountConfig config = accountConfigRepository.findByCompanyId(companyId)
                .orElseGet(() -> {
                    PayrollAccountConfig c = new PayrollAccountConfig();
                    c.setCompany(company);
                    return c;
                });

        config.setSalaryExpenseAccount(resolveAccount(body, "salaryExpenseAccountId"));
        config.setSalaryPayableAccount(resolveAccount(body, "salaryPayableAccountId"));
        config.setBankCashAccount(resolveAccount(body, "bankCashAccountId"));

        return toConfigDto(accountConfigRepository.save(config));
    }

    private Account resolveAccount(Map<String, Object> body, String key) {
        Object val = body.get(key);
        if (val == null) return null;
        String s = val.toString().trim();
        if (s.isEmpty() || s.equals("null")) return null;
        return accountRepository.findById(Long.valueOf(s))
                .orElseThrow(() -> new RuntimeException("Account not found: " + s));
    }
}