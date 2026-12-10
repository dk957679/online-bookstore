package com.bookstore.dto.order;

public record CheckoutResponseDTO(

        String message,

        OrderResponseDTO order

) {
}