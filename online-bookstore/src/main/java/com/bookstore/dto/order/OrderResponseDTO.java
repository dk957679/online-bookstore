package com.bookstore.dto.order;

import com.bookstore.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponseDTO(

        Long orderId,

        Long userId,

        String customerName,

        List<OrderItemResponseDTO> items,

        Integer totalItems,

        BigDecimal totalAmount,

        OrderStatus status,

        LocalDateTime createdAt

) {
}