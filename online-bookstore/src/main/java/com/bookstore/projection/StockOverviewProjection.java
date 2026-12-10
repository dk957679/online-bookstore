package com.bookstore.projection;

public interface StockOverviewProjection {

    Long getTotalBooks();

    Long getTotalStockUnits();

    Long getLowStockBooks();

    Long getOutOfStockBooks();
}