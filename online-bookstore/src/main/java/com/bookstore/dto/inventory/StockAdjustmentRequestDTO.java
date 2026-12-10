package com.bookstore.dto.inventory;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StockAdjustmentRequestDTO(

        @NotNull(message = "Quantity is required")
        Integer quantity,

        @NotNull(message = "Reason is required")
        @Size(min = 3, max = 500,
                message = "Reason must contain between 3 and 500 characters")
        String reason

) {}