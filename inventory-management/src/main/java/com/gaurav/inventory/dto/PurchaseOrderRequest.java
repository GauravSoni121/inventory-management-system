package com.gaurav.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PurchaseOrderRequest(

        @NotBlank
        String supplierName,

        @NotBlank
        String warehouseCode,

        @NotEmpty
        @Size(max = 100)
        List<@Valid OrderItemRequest> items
) {
}