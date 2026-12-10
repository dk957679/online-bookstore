package com.bookstore.controller;

import com.bookstore.dto.report.OrderStatusSummaryDTO;
import com.bookstore.dto.report.PaymentStatusSummaryDTO;
import com.bookstore.service.ReportService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/admin/reports")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
public class AdminReportController {

    private final ReportService reportService;

    public AdminReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/orders/summary")
    public ResponseEntity<List<OrderStatusSummaryDTO>> getOrderSummary() {

        return ResponseEntity.ok(
                reportService.getOrderSummary()
        );
    }

    @GetMapping("/payments/summary")
    public ResponseEntity<List<PaymentStatusSummaryDTO>> getPaymentSummary() {

        return ResponseEntity.ok(
                reportService.getPaymentSummary()
        );
    }
}