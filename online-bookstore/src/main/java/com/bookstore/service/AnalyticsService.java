package com.bookstore.service;

import com.bookstore.dto.analytics.DashboardSummaryDTO;
import com.bookstore.dto.analytics.TopSellingBookDTO;
import com.bookstore.enums.OrderStatus;
import com.bookstore.enums.PaymentStatus;
import com.bookstore.entity.UserRole;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.OrderItemRepository;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.PaymentRepository;
import com.bookstore.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public DashboardSummaryDTO getDashboardSummary(
            LocalDate from,
            LocalDate to) {

        LocalDateTime start = validateAndGetStart(from, to);
        LocalDateTime end = to.plusDays(1).atStartOfDay();

        return new DashboardSummaryDTO(

                paymentRepository.calculateRevenue(
                        PaymentStatus.SUCCESS, start, end),

                getOrderCount(OrderStatus.PENDING, start, end)
                        + getOrderCount(OrderStatus.CONFIRMED, start, end)
                        + getOrderCount(OrderStatus.CANCELLED, start, end),

                getOrderCount(OrderStatus.CONFIRMED, start, end),

                getOrderCount(OrderStatus.PENDING, start, end),

                getOrderCount(OrderStatus.CANCELLED, start, end),

                paymentRepository
                        .countByStatusAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
                                PaymentStatus.SUCCESS, start, end),

                paymentRepository
                        .countByStatusAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
                                PaymentStatus.FAILED, start, end),

                userRepository.countByRole(UserRole.CUSTOMER),

                bookRepository.count()
        );
    }

    public List<TopSellingBookDTO> getTopSellingBooks(
            LocalDate from,
            LocalDate to,
            int limit) {

        LocalDateTime start = validateAndGetStart(from, to);
        LocalDateTime end = to.plusDays(1).atStartOfDay();

        if (limit < 1 || limit > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Limit must be between 1 and 50"
            );
        }

        return orderItemRepository.findTopSellingBooks(
                        OrderStatus.CONFIRMED,
                        start,
                        end,
                        PageRequest.of(0, limit)
                )
                .stream()
                .map(item -> new TopSellingBookDTO(
                        item.getBookId(),
                        item.getBookTitle(),
                        item.getUnitsSold(),
                        item.getRevenue()
                ))
                .toList();
    }

    private long getOrderCount(
            OrderStatus status,
            LocalDateTime start,
            LocalDateTime end) {

        return orderRepository
                .countByStatusAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
                        status, start, end);
    }

    private LocalDateTime validateAndGetStart(
            LocalDate from,
            LocalDate to) {

        if (from == null || to == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Both from and to dates are required"
            );
        }

        if (from.isAfter(to)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "From date cannot be after to date"
            );
        }

        return from.atStartOfDay();
    }
}