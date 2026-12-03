
package com.gaurav.inventory.repository;

import com.gaurav.inventory.entity.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository
        extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductIdAndWarehouseCode(
            Long productId, String warehouseCode);

    List<Inventory> findByWarehouseCode(String warehouseCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT i FROM Inventory i
            WHERE i.product.id = :productId
            AND i.warehouseCode = :warehouseCode
            """)
    Optional<Inventory> findforUdate(
            @Param("productId") Long productId,
            @Param("warehouseCode") String warehouseCode
    );
}
