package com.bookstore.repository;

import com.bookstore.enums.PaymentStatus;

import java.math.BigDecimal;

public interface PaymentStatusSummaryProjection {

    PaymentStatus getStatus();

    Long getTotalPayments();

    BigDecimal getTotalAmount();
}