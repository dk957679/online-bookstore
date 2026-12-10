package com.bookstore.dto.analytics;

import java.math.BigDecimal;

public record DashboardSummaryDTO(
        BigDecimal totalRevenue,
        long totalOrders,
        long confirmedOrders,
        long pendingOrders,
        long cancelledOrders,
        long successfulPayments,
        long failedPayments,
        long totalCustomers,
        long totalBooks
) {
}