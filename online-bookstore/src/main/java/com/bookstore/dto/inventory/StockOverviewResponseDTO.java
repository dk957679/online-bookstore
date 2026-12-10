package com.bookstore.dto.inventory;

public record StockOverviewResponseDTO(
        Long totalBooks,
        Long totalStockUnits,
        Long lowStockBooks,
        Long outOfStockBooks
) {}