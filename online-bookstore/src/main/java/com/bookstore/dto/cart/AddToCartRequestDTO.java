package com.bookstore.dto.cart;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddToCartRequestDTO(

        @NotNull(message = "Book ID is required")
        @Positive(message = "Book ID must be greater than zero")
        Long bookId,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        Integer quantity

) {
}