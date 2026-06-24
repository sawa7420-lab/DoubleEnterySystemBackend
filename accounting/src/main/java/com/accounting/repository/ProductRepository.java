package com.accounting.repository;

import com.accounting.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Company's own products
    List<Product> findByCompanyIdAndActiveTrue(Long companyId);
    List<Product> findByCompanyId(Long companyId);

    // Vendor's products
    List<Product> findByVendorIdAndActiveTrue(Long vendorId);
    List<Product> findByVendorId(Long vendorId);

    // All vendor products (visible to all companies for purchasing)
    List<Product> findByVendorIsNotNullAndActiveTrue();

    // Products available to a company = own products + all vendor products
    @Query("SELECT p FROM Product p WHERE p.active = true AND " +
           "(p.company.id = :companyId OR p.vendor IS NOT NULL)")
    List<Product> findAvailableForCompany(@Param("companyId") Long companyId);

    // All vendor products from a specific vendor
    List<Product> findByVendorIdAndActiveTrue(Long vendorId, org.springframework.data.domain.Sort sort);

    boolean existsByNameAndCompanyId(String name, Long companyId);
    boolean existsByNameAndVendorId(String name, Long vendorId);
}