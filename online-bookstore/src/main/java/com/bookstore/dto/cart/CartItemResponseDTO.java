package com.bookstore.dto.cart;

import java.math.BigDecimal;

public record CartItemResponseDTO(

        Long cartItemId,
        Long bookId,
        String title,
        String author,
        BigDecimal price,
        Integer quantity,
        BigDecimal subtotal

) {
}