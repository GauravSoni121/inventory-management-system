package com.gaurav.inventory.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequest (

    @NotNull(message = "Product name is required")
    @Size(max = 120)
    String name,

    @NotNull(message = "SKU is required")
    @Size(max = 50)
    String sku,

    @Size(max = 500)
    String description,

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be positive")
    @Digits(integer = 10, fraction = 2)
    BigDecimal price,

    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    Integer quantity,

    @NotNull(message = "Low stock threshold is required")
    @Min(value = 0, message = "Threshold cannot be negative")
    Integer lowStockThreshold

)  {}

