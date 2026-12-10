package com.bookstore.dto.inventory;

public record LowStockResponseDTO(
        Long bookId,
        String title,
        String author,
        Integer availableStock,
        Integer lowStockThreshold
) {}