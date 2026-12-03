
package com.gaurav.inventory.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "inventory",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"product_id", "warehouse_code"}
        )
)
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "warehouse_code", nullable = false, length = 30)
    private String warehouseCode;

    @Column(nullable = false)
    private Integer quantity = 0;


    @Version
    private Long version;

    public Inventory() {}

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public String getWarehouseCode() { return warehouseCode; }
    public Integer getQuantity() { return quantity; }
    public Long getVersion() { return version; }

    public void setProduct(Product product) {
        this.product = product;
    }

    public void setWarehouseCode(String warehouseCode) {
        this.warehouseCode = warehouseCode;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
