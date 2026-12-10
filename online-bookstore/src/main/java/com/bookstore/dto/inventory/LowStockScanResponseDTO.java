package com.bookstore.dto.inventory;

public record LowStockScanResponseDTO(
        Integer scannedBooks,
        Long openAlerts
) {}