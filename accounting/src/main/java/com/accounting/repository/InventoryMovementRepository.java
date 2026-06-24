package com.accounting.repository;

import com.accounting.model.InventoryMovement;
import com.accounting.model.InventoryMovement.MovementType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, Long> {

    List<InventoryMovement> findByCompanyIdOrderByDateDesc(Long companyId);

    List<InventoryMovement> findByProductIdAndCompanyIdOrderByDateDesc(Long productId, Long companyId);

    List<InventoryMovement> findByCompanyIdAndDateBetweenOrderByDateDesc(
            Long companyId, LocalDate from, LocalDate to);

    List<InventoryMovement> findByCompanyIdAndMovementTypeOrderByDateDesc(
            Long companyId, MovementType movementType);
}