package com.bookstore.dto.report;

import com.bookstore.enums.PaymentStatus;

import java.math.BigDecimal;

public record PaymentStatusSummaryDTO(
        PaymentStatus status,
        Long totalPayments,
        BigDecimal totalAmount
) {}