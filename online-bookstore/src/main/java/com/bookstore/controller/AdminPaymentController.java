package com.bookstore.controller;

import com.bookstore.dto.payment.PaymentResponseDTO;
import com.bookstore.enums.PaymentStatus;
import com.bookstore.service.PaymentService;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/admin/payments")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
public class AdminPaymentController {

    private final PaymentService paymentService;

    public AdminPaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // View all payments with optional status filtering
    @GetMapping("/page")
    public ResponseEntity<Page<PaymentResponseDTO>> getAllPayments(

            @RequestParam(required = false)
            PaymentStatus status,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "createdAt")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String direction) {

        Page<PaymentResponseDTO> payments =
                paymentService.getAllPayments(
                        status,
                        page,
                        size,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(payments);
    }

    // View payment details by ID
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponseDTO> getPaymentDetails(
            @PathVariable Long paymentId) {

        PaymentResponseDTO payment =
                paymentService.getPaymentDetails(paymentId);

        return ResponseEntity.ok(payment);
    }
}