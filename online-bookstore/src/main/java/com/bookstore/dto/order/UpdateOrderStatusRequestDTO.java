package com.bookstore.dto.order;

import com.bookstore.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequestDTO(

        @NotNull(message = "Order status is required")
        OrderStatus status

) {
}