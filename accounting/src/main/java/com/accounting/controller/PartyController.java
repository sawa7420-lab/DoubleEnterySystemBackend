package com.accounting.controller;

import com.accounting.model.Company;
import com.accounting.model.Party;
import com.accounting.model.PartyType;
import com.accounting.repository.CompanyRepository;
import com.accounting.repository.PartyRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/parties")
public class PartyController {

    private final PartyRepository partyRepository;
    private final CompanyRepository companyRepository;

    public PartyController(PartyRepository partyRepository,
                           CompanyRepository companyRepository) {
        this.partyRepository  = partyRepository;
        this.companyRepository = companyRepository;
    }

    /**
     * GET /api/parties?companyId=1
     * GET /api/parties?companyId=1&type=CUSTOMER   (only customers)
     * GET /api/parties?companyId=1&type=VENDOR     (only vendors)
     * GET /api/parties?companyId=1&forSale=true    (CUSTOMER + BOTH)
     * GET /api/parties?companyId=1&forPurchase=true (VENDOR + BOTH)
     */
    @GetMapping
    public ResponseEntity<List<Party>> getAll(
            @RequestParam Long companyId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean forSale,
            @RequestParam(required = false) Boolean forPurchase) {

        if (Boolean.TRUE.equals(forSale)) {
            // For a sale: can pick CUSTOMER or BOTH
            return ResponseEntity.ok(
                partyRepository.findByCompanyIdAndTypeIn(
                    companyId,
                    Arrays.asList(PartyType.CUSTOMER, PartyType.BOTH)
                )
            );
        }

        if (Boolean.TRUE.equals(forPurchase)) {
            // For a purchase: can pick VENDOR or BOTH
            return ResponseEntity.ok(
                partyRepository.findByCompanyIdAndTypeIn(
                    companyId,
                    Arrays.asList(PartyType.VENDOR, PartyType.BOTH)
                )
            );
        }

        if (type != null && !type.isBlank()) {
            return ResponseEntity.ok(
                partyRepository.findByCompanyIdAndType(
                    companyId,
                    PartyType.valueOf(type.toUpperCase())
                )
            );
        }

        return ResponseEntity.ok(partyRepository.findByCompanyId(companyId));
    }

    @PostMapping
    public ResponseEntity<Party> create(
            @RequestParam Long companyId,
            @RequestBody Party party) {

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        party.setCompany(company);
        return ResponseEntity.ok(partyRepository.save(party));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Party> update(
            @PathVariable Long id,
            @RequestBody Party updated) {

        Party party = partyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Party not found"));

        party.setName(updated.getName());
        party.setType(updated.getType());
        party.setPhone(updated.getPhone());
        party.setAddress(updated.getAddress());

        return ResponseEntity.ok(partyRepository.save(party));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        partyRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}