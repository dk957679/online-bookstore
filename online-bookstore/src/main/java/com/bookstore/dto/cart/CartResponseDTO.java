package com.bookstore.dto.cart;

import java.math.BigDecimal;
import java.util.List;

public record CartResponseDTO(

        Long cartId,
        Long userId,
        List<CartItemResponseDTO> items,
        Integer totalItems,
        BigDecimal totalPrice

) {
}