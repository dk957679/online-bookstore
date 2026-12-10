package com.bookstore.dto.review;

import java.time.LocalDateTime;

public record ReviewResponseDTO(
        Long reviewId,
        Long bookId,
        String bookTitle,
        Long userId,
        String customerName,
        Integer rating,
        String comment,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}