package com.bookstore.controller;

import com.bookstore.dto.notification.NotificationResponseDTO;
import com.bookstore.entity.AppUser;
import com.bookstore.repository.UserRepository;
import com.bookstore.service.NotificationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    private AppUser getCurrentUser(Authentication authentication) {
        return userRepository
                .findByEmailIgnoreCaseOrMobileNumber(
                        authentication.getName(),
                        authentication.getName()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    @GetMapping
    public Page<NotificationResponseDTO> getMyNotifications(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return notificationService.getMyNotifications(
                getCurrentUser(authentication), page, size, false);
    }

    @GetMapping("/unread")
    public Page<NotificationResponseDTO> getUnreadNotifications(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return notificationService.getMyNotifications(
                getCurrentUser(authentication), page, size, true);
    }

    @GetMapping("/unread/count")
    public long getUnreadCount(Authentication authentication) {
        return notificationService.getUnreadCount(
                getCurrentUser(authentication));
    }

    @PatchMapping("/{notificationId}/read")
    public NotificationResponseDTO markAsRead(
            Authentication authentication,
            @PathVariable Long notificationId) {

        return notificationService.markAsRead(
                getCurrentUser(authentication), notificationId);
    }

    @PatchMapping("/read-all")
    public String markAllAsRead(Authentication authentication) {

        int updated = notificationService.markAllAsRead(
                getCurrentUser(authentication));

        return updated + " notification(s) marked as read";
    }
}