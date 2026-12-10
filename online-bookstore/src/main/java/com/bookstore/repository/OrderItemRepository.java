package com.bookstore.repository;

import com.bookstore.entity.OrderItem;
import com.bookstore.enums.OrderStatus;
import com.bookstore.repository.projection.TopSellingBookProjection;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, Long> {

    @Query("""
        SELECT
            oi.book.id AS bookId,
            oi.bookTitle AS bookTitle,
            SUM(oi.quantity) AS unitsSold,
            SUM(oi.unitPrice * oi.quantity) AS revenue
        FROM OrderItem oi
        WHERE oi.order.status = :status
          AND oi.order.createdAt >= :start
          AND oi.order.createdAt < :end
        GROUP BY oi.book.id, oi.bookTitle
        ORDER BY SUM(oi.quantity) DESC
        """)
    List<TopSellingBookProjection> findTopSellingBooks(
            @Param("status") OrderStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            Pageable pageable
    );
}