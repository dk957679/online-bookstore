package com.bookstore.service;

import com.bookstore.dto.notification.NotificationResponseDTO;
import com.bookstore.entity.AppUser;
import com.bookstore.entity.Notification;
import com.bookstore.enums.NotificationType;
import com.bookstore.entity.UserRole;
import com.bookstore.repository.NotificationRepository;
import com.bookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public void createForUser(
            AppUser recipient,
            NotificationType type,
            String title,
            String message,
            String referenceType,
            Long referenceId) {

        Notification notification = Notification.builder()
                .recipient(recipient)
                .type(type)
                .title(title)
                .message(message)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .read(false)
                .build();

        notificationRepository.save(notification);
    }

    public void notifyAdmins(
            NotificationType type,
            String title,
            String message,
            String referenceType,
            Long referenceId) {

        userRepository.findAllByRole(UserRole.ADMIN)
                .forEach(admin -> createForUser(
                        admin, type, title, message,
                        referenceType, referenceId
                ));
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponseDTO> getMyNotifications(
            AppUser user, int page, int size, boolean unreadOnly) {

        Pageable pageable = createPageable(page, size);

        Page<Notification> notifications = unreadOnly
                ? notificationRepository
                .findAllByRecipientIdAndReadFalseOrderByCreatedAtDesc(
                        user.getId(), pageable)
                : notificationRepository
                .findAllByRecipientIdOrderByCreatedAtDesc(
                        user.getId(), pageable);

        return notifications.map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(AppUser user) {
        return notificationRepository
                .countByRecipientIdAndReadFalse(user.getId());
    }

    public NotificationResponseDTO markAsRead(
            AppUser user, Long notificationId) {

        Notification notification = notificationRepository
                .findByIdAndRecipientId(notificationId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"
                ));

        notification.setRead(true);

        return toDTO(notificationRepository.save(notification));
    }

    public int markAllAsRead(AppUser user) {

        var notifications = notificationRepository
                .findAllByRecipientIdAndReadFalseOrderByCreatedAtDesc(
                        user.getId(), Pageable.unpaged());

        notifications.forEach(notification -> notification.setRead(true));

        notificationRepository.saveAll(notifications.getContent());

        return notifications.getNumberOfElements();
    }

    private Pageable createPageable(int page, int size) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Page cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100");
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
    }

    private NotificationResponseDTO toDTO(Notification notification) {

        return new NotificationResponseDTO(
                notification.getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getReferenceType(),
                notification.getReferenceId(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}