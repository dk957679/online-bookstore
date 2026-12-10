package com.bookstore.dto.inventory;

import com.bookstore.enums.InventoryAlertStatus;

import java.time.LocalDateTime;

public record InventoryAlertResponseDTO(
        Long alertId,
        Long bookId,
        String bookTitle,
        String message,
        InventoryAlertStatus status,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt
) {}