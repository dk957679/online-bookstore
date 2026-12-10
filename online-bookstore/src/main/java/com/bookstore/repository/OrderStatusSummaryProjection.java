package com.bookstore.repository;

import com.bookstore.enums.OrderStatus;

import java.math.BigDecimal;

public interface OrderStatusSummaryProjection {

    OrderStatus getStatus();

    Long getTotalOrders();

    BigDecimal getTotalAmount();
}