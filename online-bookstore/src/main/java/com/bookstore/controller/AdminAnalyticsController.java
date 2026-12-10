package com.bookstore.controller;

import com.bookstore.dto.analytics.DashboardSummaryDTO;
import com.bookstore.dto.analytics.TopSellingBookDTO;
import com.bookstore.service.AnalyticsService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class AdminAnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    public DashboardSummaryDTO getDashboardSummary(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to) {

        return analyticsService.getDashboardSummary(from, to);
    }

    @GetMapping("/top-selling-books")
    public List<TopSellingBookDTO> getTopSellingBooks(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to,

            @RequestParam(defaultValue = "10") int limit) {

        return analyticsService.getTopSellingBooks(from, to, limit);
    }
}