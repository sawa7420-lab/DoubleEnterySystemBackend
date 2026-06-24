package com.accounting.repository;

import com.accounting.model.Party;
import com.accounting.model.PartyType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PartyRepository extends JpaRepository<Party, Long> {

    // All parties for a company
    List<Party> findByCompanyId(Long companyId);

    // Filter by type (CUSTOMER / VENDOR / BOTH)
    List<Party> findByCompanyIdAndType(Long companyId, PartyType type);

    // Both + BOTH — used to show valid parties for a transaction type
    List<Party> findByCompanyIdAndTypeIn(Long companyId, List<PartyType> types);
}