package com.bookstore.repository;

import com.bookstore.entity.InventoryAlert;
import com.bookstore.enums.InventoryAlertStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryAlertRepository
        extends JpaRepository<InventoryAlert, Long> {

    boolean existsByBookIdAndStatus(
            Long bookId,
            InventoryAlertStatus status
    );

    List<InventoryAlert> findAllByBookIdAndStatus(
            Long bookId,
            InventoryAlertStatus status
    );

    Page<InventoryAlert> findAllByOrderByCreatedAtDesc(
            Pageable pageable
    );

    long countByStatus(InventoryAlertStatus status);
}