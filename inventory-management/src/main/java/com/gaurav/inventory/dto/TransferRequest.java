package com.gaurav.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TransferRequest(
        @NotNull @Min(1) Long productId,
        @NotBlank String sourceWarehouse,
        @NotBlank String destinationWarehouse,
        @NotNull @Min(1) Integer quantity
) {}