package com.bookstore.dto.inventory;

import com.bookstore.enums.InventoryMovementType;

import java.time.LocalDateTime;

public record InventoryMovementResponseDTO(
        Long movementId,
        Long bookId,
        String bookTitle,
        InventoryMovementType movementType,
        Integer quantity,
        Integer previousStock,
        Integer newStock,
        String reason,
        Long referenceOrderId,
        Long performedByUserId,
        LocalDateTime createdAt
) {}