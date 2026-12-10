package com.bookstore.dto.review;

public record BookRatingSummaryDTO(
        Long bookId,
        String bookTitle,
        Double averageRating,
        Long totalReviews
) {}