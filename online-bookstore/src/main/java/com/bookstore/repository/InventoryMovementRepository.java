package com.bookstore.repository;

import com.bookstore.entity.InventoryMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InventoryMovementRepository
        extends JpaRepository<InventoryMovement, Long> {

    List<InventoryMovement> findAllByBookIdOrderByCreatedAtDesc(
            Long bookId
    );

    List<InventoryMovement> findAllByOrderByCreatedAtDesc();

    Page<InventoryMovement> findAllByBookId(
            Long bookId,
            Pageable pageable
    );

    Page<InventoryMovement> findAllBy(
            Pageable pageable
    );
}