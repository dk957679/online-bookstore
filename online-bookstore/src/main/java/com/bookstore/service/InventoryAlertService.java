package com.bookstore.service;

import com.bookstore.dto.inventory.InventoryAlertResponseDTO;
import com.bookstore.dto.inventory.LowStockScanResponseDTO;
import com.bookstore.entity.Book;
import com.bookstore.entity.InventoryAlert;
import com.bookstore.enums.InventoryAlertStatus;
import com.bookstore.enums.NotificationType;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.InventoryAlertRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryAlertService {

    private final BookRepository bookRepository;
    private final InventoryAlertRepository alertRepository;
    private final NotificationService notificationService;

    public InventoryAlertService(
            BookRepository bookRepository,
            InventoryAlertRepository alertRepository,NotificationService notificationService) {

        this.bookRepository = bookRepository;
        this.alertRepository = alertRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public void synchronizeStockAlert(Book book) {

        boolean isLowStock =
                book.getStockQuantity() <= book.getLowStockThreshold();

        List<InventoryAlert> openAlerts =
                alertRepository.findAllByBookIdAndStatus(
                        book.getId(),
                        InventoryAlertStatus.OPEN
                );

        if (isLowStock) {

            if (openAlerts.isEmpty()) {

                InventoryAlert alert = new InventoryAlert();
                notificationService.notifyAdmins(
                        NotificationType.LOW_STOCK,
                        "Low stock alert",
                        "Book '" + book.getTitle()
                                + "' has only " + book.getStockQuantity()
                                + " units remaining. Threshold: "
                                + book.getLowStockThreshold() + ".",
                        "BOOK",
                        book.getId()
                );

                alert.setBook(book);

                alert.setMessage(
                        "Low stock alert: " + book.getTitle()
                                + " has " + book.getStockQuantity()
                                + " units remaining. Threshold: "
                                + book.getLowStockThreshold()
                );

                alert.setStatus(InventoryAlertStatus.OPEN);

                alertRepository.save(alert);
            }

        } else {

            for (InventoryAlert alert : openAlerts) {

                alert.setStatus(InventoryAlertStatus.RESOLVED);
                alert.setResolvedAt(LocalDateTime.now());
            }

            if (!openAlerts.isEmpty()) {
                alertRepository.saveAll(openAlerts);
            }
        }
    }

    @Transactional(readOnly = true)
    public Page<InventoryAlertResponseDTO> getAlerts(
            int page,
            int size,
            String direction) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100"
            );
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be asc or desc"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, "createdAt")
        );

        return alertRepository
                .findAllByOrderByCreatedAtDesc(pageable)
                .map(this::convertToDTO);
    }

    @Transactional
    public LowStockScanResponseDTO scanLowStockBooks() {

        List<Book> lowStockBooks =
                bookRepository.findLowStockBooks();

        for (Book book : lowStockBooks) {
            synchronizeStockAlert(book);
        }

        long openAlerts = alertRepository.countByStatus(
                InventoryAlertStatus.OPEN
        );

        return new LowStockScanResponseDTO(
                lowStockBooks.size(),
                openAlerts
        );
    }

    private InventoryAlertResponseDTO convertToDTO(
            InventoryAlert alert) {

        return new InventoryAlertResponseDTO(
                alert.getId(),
                alert.getBook().getId(),
                alert.getBook().getTitle(),
                alert.getMessage(),
                alert.getStatus(),
                alert.getCreatedAt(),
                alert.getResolvedAt()
        );
    }
}