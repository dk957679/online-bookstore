package com.bookstore.controller;

import com.bookstore.dto.order.OrderResponseDTO;
import com.bookstore.dto.order.UpdateOrderStatusRequestDTO;
import com.bookstore.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Admin can view all customer orders
    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> getAllOrders() {

        List<OrderResponseDTO> orders =
                orderService.getAllOrders();

        return ResponseEntity.ok(orders);
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderResponseDTO> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequestDTO dto) {

        OrderResponseDTO response =
                orderService.updateOrderStatus(orderId, dto);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/page")
    public ResponseEntity<Page<OrderResponseDTO>> getAllOrdersWithPagination(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "createdAt") String sortBy,

            @RequestParam(defaultValue = "desc") String direction) {

        Page<OrderResponseDTO> orders =
                orderService.getAllOrdersWithPagination(
                        page,
                        size,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(orders);
    }

}