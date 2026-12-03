
package com.gaurav.inventory.repository;

import com.gaurav.inventory.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository
        extends JpaRepository<StockMovement, Long> {

    List<StockMovement>
    findByInventoryIdOrderByCreatedAtDesc(Long inventoryId);
}
