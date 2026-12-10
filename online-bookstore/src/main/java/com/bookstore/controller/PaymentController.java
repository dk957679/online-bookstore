package com.bookstore.controller;

import com.bookstore.dto.payment.PaymentResponseDTO;
import com.bookstore.dto.payment.SimulatePaymentRequestDTO;
import com.bookstore.service.PaymentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@PreAuthorize("hasRole('CUSTOMER')")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/orders/{orderId}/simulate")
    public ResponseEntity<PaymentResponseDTO> simulatePayment(
            @PathVariable Long orderId,
            @Valid @RequestBody SimulatePaymentRequestDTO request) {

        PaymentResponseDTO response =
                paymentService.simulatePayment(orderId, request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-payments")
    public ResponseEntity<List<PaymentResponseDTO>> getMyPayments() {

        List<PaymentResponseDTO> payments =
                paymentService.getMyPayments();

        return ResponseEntity.ok(payments);
    }
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponseDTO> getPaymentById(
            @PathVariable Long paymentId) {

        PaymentResponseDTO payment =
                paymentService.getPaymentById(paymentId);

        return ResponseEntity.ok(payment);
    }

}