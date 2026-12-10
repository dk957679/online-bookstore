package com.bookstore.dto.inventory;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

public record UpdateLowStockThresholdDTO(

        @NotNull(message = "Low stock threshold is required")
        @Min(value = 0, message = "Threshold cannot be negative")
        Integer lowStockThreshold

) {}