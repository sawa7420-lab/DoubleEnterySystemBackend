package com.accounting.service;

import com.accounting.dto.ProductRequest;
import com.accounting.dto.ProductResponse;
import com.accounting.model.*;
import com.accounting.repository.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CompanyRepository companyRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public ProductService(ProductRepository productRepository,
                          CompanyRepository companyRepository,
                          AccountRepository accountRepository,
                          UserRepository userRepository) {
        this.productRepository = productRepository;
        this.companyRepository = companyRepository;
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    private boolean isAdmin() {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    // ✅ null check — if auth is null for any reason, treat as non-admin, don't crash
    if (auth == null || !auth.isAuthenticated()) return false;
    return auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
}

    public List<ProductResponse> getByCompany(Long companyId) {
        List<Product> products = isAdmin()
                ? productRepository.findByCompanyId(companyId)
                : productRepository.findByCompanyIdAndActiveTrue(companyId);
        return products.stream().map(this::toDto).collect(Collectors.toList());
    }

    public ProductResponse create(ProductRequest req) {
        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        Product p = new Product();
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p.setSalePrice(req.getSalePrice());
        p.setPurchasePrice(req.getPurchasePrice());
        p.setUnit(req.getUnit());
        p.setActive(true);
        p.setCompany(company);
        setAccountFields(p, req);

        return toDto(productRepository.save(p));
    }

    public ProductResponse update(Long id, ProductRequest req) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p.setSalePrice(req.getSalePrice());
        p.setPurchasePrice(req.getPurchasePrice());
        p.setUnit(req.getUnit());
        setAccountFields(p, req);

        return toDto(productRepository.save(p));
    }

    public void delete(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        p.setActive(false);
        productRepository.save(p);
    }

    private void setAccountFields(Product p, ProductRequest req) {
        if (req.getDefaultSaleDebitAccountId() != null)
            p.setDefaultSaleDebitAccount(
                accountRepository.findById(req.getDefaultSaleDebitAccountId()).orElse(null));
        if (req.getDefaultSaleCreditAccountId() != null)
            p.setDefaultSaleCreditAccount(
                accountRepository.findById(req.getDefaultSaleCreditAccountId()).orElse(null));
        if (req.getDefaultPurchaseDebitAccountId() != null)
            p.setDefaultPurchaseDebitAccount(
                accountRepository.findById(req.getDefaultPurchaseDebitAccountId()).orElse(null));
        if (req.getDefaultPurchaseCreditAccountId() != null)
            p.setDefaultPurchaseCreditAccount(
                accountRepository.findById(req.getDefaultPurchaseCreditAccountId()).orElse(null));
    }

    public ProductResponse toDto(Product p) {
        ProductResponse r = new ProductResponse();
        r.setId(p.getId());
        r.setName(p.getName());
        r.setDescription(p.getDescription());
        r.setSalePrice(p.getSalePrice());
        r.setPurchasePrice(p.getPurchasePrice());
        r.setUnit(p.getUnit());
        r.setActive(p.isActive());
        if (p.getCompany() != null) r.setCompanyId(p.getCompany().getId());
        if (p.getDefaultSaleDebitAccount() != null) {
            r.setDefaultSaleDebitAccountId(p.getDefaultSaleDebitAccount().getId());
            r.setDefaultSaleDebitAccountName(p.getDefaultSaleDebitAccount().getName());
        }
        if (p.getDefaultSaleCreditAccount() != null) {
            r.setDefaultSaleCreditAccountId(p.getDefaultSaleCreditAccount().getId());
            r.setDefaultSaleCreditAccountName(p.getDefaultSaleCreditAccount().getName());
        }
        if (p.getDefaultPurchaseDebitAccount() != null) {
            r.setDefaultPurchaseDebitAccountId(p.getDefaultPurchaseDebitAccount().getId());
            r.setDefaultPurchaseDebitAccountName(p.getDefaultPurchaseDebitAccount().getName());
        }
        if (p.getDefaultPurchaseCreditAccount() != null) {
            r.setDefaultPurchaseCreditAccountId(p.getDefaultPurchaseCreditAccount().getId());
            r.setDefaultPurchaseCreditAccountName(p.getDefaultPurchaseCreditAccount().getName());
        }
        return r;
    }
}