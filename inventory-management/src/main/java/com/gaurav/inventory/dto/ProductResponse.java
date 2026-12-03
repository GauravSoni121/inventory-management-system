
package com.gaurav.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        String name,
        String sku,
        String description,
        BigDecimal price,
        Integer quantity,
        Integer lowStockThreshold,
        LocalDateTime createdAt
) {}
