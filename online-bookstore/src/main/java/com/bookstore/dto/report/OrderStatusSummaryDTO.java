package com.bookstore.dto.report;

import com.bookstore.enums.OrderStatus;

import java.math.BigDecimal;

public record OrderStatusSummaryDTO(
        OrderStatus status,
        Long totalOrders,
        BigDecimal totalAmount
) {}