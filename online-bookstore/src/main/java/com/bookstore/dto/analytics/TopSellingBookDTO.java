package com.bookstore.dto.analytics;

import java.math.BigDecimal;

public record TopSellingBookDTO(
        Long bookId,
        String bookTitle,
        Long unitsSold,
        BigDecimal revenue
) {
}