package com.accounting.service;

import com.accounting.dto.AccountDto;
import com.accounting.model.Account;
import com.accounting.model.Company;
import com.accounting.repository.AccountRepository;
import com.accounting.repository.CompanyRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CompanyRepository companyRepository;

    public AccountService(AccountRepository accountRepository, CompanyRepository companyRepository) {
        this.accountRepository = accountRepository;
        this.companyRepository = companyRepository;
    }

    public List<AccountDto> getAccountsByCompany(Long companyId) {
        return accountRepository.findByCompanyId(companyId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public AccountDto createAccount(AccountDto dto) {
        Company company = companyRepository.findById(dto.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));
        Account account = Account.builder()
                .name(dto.getName())
                .type(dto.getType())
                .company(company)
                .build();
        return toDto(accountRepository.save(account));
    }

    public AccountDto updateAccount(Long id, AccountDto dto) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        account.setName(dto.getName());
        account.setType(dto.getType());
        return toDto(accountRepository.save(account));
    }

    public void deleteAccount(Long id) {
        accountRepository.deleteById(id);
    }

    private AccountDto toDto(Account a) {
        AccountDto dto = new AccountDto();
        dto.setId(a.getId());
        dto.setName(a.getName());
        dto.setType(a.getType());
        dto.setCompanyId(a.getCompany().getId());
        return dto;
    }
}