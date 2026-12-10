package com.bookstore.repository;

import com.bookstore.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.bookstore.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrderId(Long orderId);

    boolean existsByOrderId(Long orderId);

    List<Payment> findAllByOrderUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Payment> findByIdAndOrderUserId(Long paymentId, Long userId);

    Page<Payment> findAllByStatus(
            PaymentStatus status,
            Pageable pageable
    );

    @Query("""
       SELECT
           p.status AS status,
           COUNT(p) AS totalPayments,
           COALESCE(SUM(p.amount), 0) AS totalAmount
       FROM Payment p
       GROUP BY p.status
       """)
    List<PaymentStatusSummaryProjection> getPaymentSummaryByStatus();

    @Query("""
    SELECT COALESCE(SUM(p.amount), 0)
    FROM Payment p
    WHERE p.status = :status
      AND p.createdAt >= :start
      AND p.createdAt < :end
    """)
    BigDecimal calculateRevenue(
            @Param("status") PaymentStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    long countByStatusAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
            PaymentStatus status,
            LocalDateTime start,
            LocalDateTime end
    );
}