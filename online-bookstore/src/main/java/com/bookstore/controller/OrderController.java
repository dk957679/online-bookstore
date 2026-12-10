
package com.bookstore.controller;

import com.bookstore.dto.order.CheckoutResponseDTO;
import com.bookstore.dto.order.OrderResponseDTO;
import com.bookstore.service.OrderService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@PreAuthorize("hasRole('CUSTOMER')")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Customer checkout API
    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponseDTO> checkout() {

        CheckoutResponseDTO response = orderService.checkout();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderResponseDTO>> getMyOrders() {

        List<OrderResponseDTO> orders = orderService.getMyOrders();

        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDTO> getOrderById(
            @PathVariable Long orderId) {

        OrderResponseDTO response =
                orderService.getOrderById(orderId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-orders/page")
    public ResponseEntity<Page<OrderResponseDTO>> getMyOrdersWithPagination(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "createdAt") String sortBy,

            @RequestParam(defaultValue = "desc") String direction) {

        Page<OrderResponseDTO> orders =
                orderService.getMyOrdersWithPagination(
                        page,
                        size,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(orders);
    }

}
