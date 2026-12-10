package com.bookstore.repository;

import com.bookstore.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    Page<Notification> findAllByRecipientIdOrderByCreatedAtDesc(
            Long recipientId, Pageable pageable);

    Page<Notification> findAllByRecipientIdAndReadFalseOrderByCreatedAtDesc(
            Long recipientId, Pageable pageable);

    Optional<Notification> findByIdAndRecipientId(
            Long id, Long recipientId);

    long countByRecipientIdAndReadFalse(Long recipientId);
}