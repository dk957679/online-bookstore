package com.bookstore.dto.payment;

import com.bookstore.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponseDTO(
        Long paymentId,
        Long orderId,
        BigDecimal amount,
        PaymentStatus status,
        String paymentMethod,
        String transactionReference,
        LocalDateTime createdAt
) {}