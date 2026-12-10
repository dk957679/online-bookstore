package com.bookstore.repository;

import com.bookstore.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.bookstore.enums.OrderStatus;
import java.time.LocalDateTime;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Fetch all orders belonging to a particular customer,
    // showing the latest order first.
    List<Order> findAllByUserIdOrderByCreatedAtDesc(Long userId);

    // Fetch a particular order only if it belongs to the given customer.
    Optional<Order> findByIdAndUserId(Long orderId, Long userId);

    // Fetch all customer orders, newest first
    List<Order> findAllByOrderByCreatedAtDesc();

    Page<Order> findAllByUserId(Long userId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
       SELECT o
       FROM Order o
       WHERE o.id = :orderId
       AND o.user.id = :userId
       """)
    Optional<Order> findByIdAndUserIdForUpdate(
            @Param("orderId") Long orderId,
            @Param("userId") Long userId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.id = :orderId")
    Optional<Order> findByIdForUpdate(
            @Param("orderId") Long orderId
    );

    @Query("""
       SELECT
           o.status AS status,
           COUNT(o) AS totalOrders,
           COALESCE(SUM(o.totalAmount), 0) AS totalAmount
       FROM Order o
       GROUP BY o.status
       """)
    List<OrderStatusSummaryProjection> getOrderSummaryByStatus();

    @Query("""
    SELECT CASE WHEN COUNT(o) > 0 THEN true ELSE false END
    FROM Order o
    JOIN o.orderItems oi
    WHERE o.user.id = :userId
      AND oi.book.id = :bookId
      AND o.status = com.bookstore.enums.OrderStatus.CONFIRMED
    """)
    boolean hasPurchasedBook(
            @Param("userId") Long userId,
            @Param("bookId") Long bookId
    );

    long countByStatusAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
            OrderStatus status,
            LocalDateTime start,
            LocalDateTime end
    );
}