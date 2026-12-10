package com.bookstore.dto.order;

import java.math.BigDecimal;

public record OrderItemResponseDTO(

        Long orderItemId,

        Long bookId,

        String bookTitle,

        String bookAuthor,

        BigDecimal unitPrice,

        Integer quantity,

        BigDecimal subtotal

) {
}