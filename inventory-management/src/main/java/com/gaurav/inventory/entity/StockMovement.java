
package com.gaurav.inventory.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "inventory_id", nullable = false)
    private Inventory inventory;

    @Column(nullable = false, length = 20)
    private String movementType;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Integer quantityAfter;

    @Column(length = 255)
    private String reason;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public StockMovement() {}

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Inventory getInventory() { return inventory; }
    public String getMovementType() { return movementType; }
    public Integer getQuantity() { return quantity; }
    public Integer getQuantityAfter() { return quantityAfter; }
    public String getReason() { return reason; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }
    public void setMovementType(String movementType) {
        this.movementType = movementType;
    }
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    public void setQuantityAfter(Integer quantityAfter) {
        this.quantityAfter = quantityAfter;
    }
    public void setReason(String reason) {
        this.reason = reason;
    }
}
