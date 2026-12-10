package com.bookstore.service;

import com.bookstore.dto.report.OrderStatusSummaryDTO;
import com.bookstore.dto.report.PaymentStatusSummaryDTO;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReportService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public ReportService(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository) {

        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderStatusSummaryDTO> getOrderSummary() {

        return orderRepository.getOrderSummaryByStatus()
                .stream()
                .map(item -> new OrderStatusSummaryDTO(
                        item.getStatus(),
                        item.getTotalOrders(),
                        item.getTotalAmount()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentStatusSummaryDTO> getPaymentSummary() {

        return paymentRepository.getPaymentSummaryByStatus()
                .stream()
                .map(item -> new PaymentStatusSummaryDTO(
                        item.getStatus(),
                        item.getTotalPayments(),
                        item.getTotalAmount()
                ))
                .toList();
    }
}