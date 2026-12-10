package com.bookstore.dto.payment;

import jakarta.validation.constraints.NotNull;

public record SimulatePaymentRequestDTO(

        @NotNull(message = "Payment result is required")
        Boolean successful

) {}