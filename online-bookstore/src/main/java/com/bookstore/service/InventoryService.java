package com.bookstore.service;

import com.bookstore.dto.inventory.*;
import com.bookstore.entity.AppUser;
import com.bookstore.entity.Book;
import com.bookstore.entity.InventoryMovement;
import com.bookstore.enums.InventoryMovementType;
import com.bookstore.projection.StockOverviewProjection;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.InventoryMovementRepository;
import com.bookstore.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class InventoryService {

    private static final Logger log =
            LoggerFactory.getLogger(InventoryService.class);

    private final BookRepository bookRepository;
    private final InventoryMovementRepository movementRepository;
    private final UserRepository userRepository;
    private final InventoryAlertService inventoryAlertService;

    public InventoryService(
            BookRepository bookRepository,
            InventoryMovementRepository movementRepository,
            UserRepository userRepository,
            InventoryAlertService inventoryAlertService) {

        this.bookRepository = bookRepository;
        this.movementRepository = movementRepository;
        this.userRepository = userRepository;
        this.inventoryAlertService = inventoryAlertService;
    }

    // Get currently authenticated admin
    private AppUser getCurrentUser() {

        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email = ((UserDetails) principal).getUsername();

        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    // Admin manually increases or decreases stock
    @Transactional
    public InventoryMovementResponseDTO adjustStock(
            Long bookId,
            StockAdjustmentRequestDTO request) {

        if (request.quantity() == 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Stock adjustment quantity cannot be zero"
            );
        }

        if (request.quantity() == Integer.MIN_VALUE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Stock adjustment quantity is too large"
            );
        }

        Book book = bookRepository.findByIdForUpdate(bookId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Book not found"
                ));

        Integer currentStock = book.getStockQuantity();

        if (currentStock == null || currentStock < 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Current book stock is invalid"
            );
        }

        long calculatedStock =
                (long) currentStock + request.quantity();

        if (calculatedStock < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient stock for this adjustment"
            );
        }

        if (calculatedStock > Integer.MAX_VALUE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Stock quantity exceeds the allowed limit"
            );
        }

        int newStock = (int) calculatedStock;

        book.setStockQuantity(newStock);
        bookRepository.save(book);
        inventoryAlertService.synchronizeStockAlert(book);

        AppUser performedBy = getCurrentUser();

        InventoryMovement movement = new InventoryMovement();

        movement.setBook(book);

        movement.setMovementType(
                request.quantity() > 0
                        ? InventoryMovementType.MANUAL_STOCK_IN
                        : InventoryMovementType.MANUAL_STOCK_OUT
        );

        movement.setQuantity(Math.abs(request.quantity()));
        movement.setPreviousStock(currentStock);
        movement.setNewStock(newStock);
        movement.setReason(request.reason().trim());
        movement.setPerformedBy(performedBy);

        InventoryMovement savedMovement =
                movementRepository.save(movement);

        log.info(
                "Inventory stock adjusted. bookId={}, movementId={}, performedByUserId={}, movementType={}, quantity={}, previousStock={}, newStock={}",
                book.getId(),
                savedMovement.getId(),
                performedBy.getId(),
                savedMovement.getMovementType(),
                savedMovement.getQuantity(),
                savedMovement.getPreviousStock(),
                savedMovement.getNewStock()
        );

        return convertToDTO(savedMovement);
    }

    // Update minimum stock threshold
    @Transactional
    public LowStockResponseDTO updateLowStockThreshold(
            Long bookId,
            UpdateLowStockThresholdDTO request) {

        Book book = bookRepository.findByIdForUpdate(bookId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Book not found"
                ));

        Integer previousThreshold = book.getLowStockThreshold();

        book.setLowStockThreshold(
                request.lowStockThreshold()
        );

        bookRepository.save(book);
        inventoryAlertService.synchronizeStockAlert(book);

        log.info(
                "Low-stock threshold updated. bookId={}, previousThreshold={}, newThreshold={}",
                book.getId(),
                previousThreshold,
                book.getLowStockThreshold()
        );

        return convertToLowStockDTO(book);
    }

    // Get all books requiring replenishment
    @Transactional(readOnly = true)
    public List<LowStockResponseDTO> getLowStockBooks() {

        List<LowStockResponseDTO> lowStockBooks =
                bookRepository.findLowStockBooks()
                        .stream()
                        .map(this::convertToLowStockDTO)
                        .toList();

        log.info(
                "Low-stock books retrieved. matchingBookCount={}",
                lowStockBooks.size()
        );

        return lowStockBooks;
    }

    // Get inventory movement history for a particular book
    @Transactional(readOnly = true)
    public List<InventoryMovementResponseDTO> getBookMovements(
            Long bookId) {

        if (!bookRepository.existsById(bookId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Book not found"
            );
        }

        return movementRepository
                .findAllByBookIdOrderByCreatedAtDesc(bookId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    private LowStockResponseDTO convertToLowStockDTO(Book book) {

        return new LowStockResponseDTO(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getStockQuantity(),
                book.getLowStockThreshold()
        );
    }

    private InventoryMovementResponseDTO convertToDTO(
            InventoryMovement movement) {

        return new InventoryMovementResponseDTO(
                movement.getId(),
                movement.getBook().getId(),
                movement.getBook().getTitle(),
                movement.getMovementType(),
                movement.getQuantity(),
                movement.getPreviousStock(),
                movement.getNewStock(),
                movement.getReason(),
                movement.getReferenceOrderId(),
                movement.getPerformedBy() == null
                        ? null
                        : movement.getPerformedBy().getId(),
                movement.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public Page<InventoryMovementResponseDTO> getBookMovementsWithPagination(
            Long bookId,
            int page,
            int size,
            String sortBy,
            String direction) {

        bookRepository.findById(bookId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Book not found"));

        Pageable pageable = createMovementPageable(
                page, size, sortBy, direction);

        return movementRepository.findAllByBookId(bookId, pageable)
                .map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public Page<InventoryMovementResponseDTO> getAllMovementsWithPagination(
            int page,
            int size,
            String sortBy,
            String direction) {

        Pageable pageable = createMovementPageable(
                page, size, sortBy, direction);

        return movementRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    private Pageable createMovementPageable(
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Page cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Page size must be between 1 and 100");
        }

        List<String> allowedFields = List.of(
                "id", "createdAt", "movementType",
                "quantity", "previousStock", "newStock"
        );

        if (!allowedFields.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid sort field");
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Direction must be asc or desc");
        }

        return PageRequest.of(
                page, size, Sort.by(sortDirection, sortBy));
    }

    @Transactional(readOnly = true)
    public StockOverviewResponseDTO getStockOverview() {

        StockOverviewProjection overview =
                bookRepository.getStockOverview();

        return new StockOverviewResponseDTO(
                overview.getTotalBooks(),
                overview.getTotalStockUnits(),
                overview.getLowStockBooks(),
                overview.getOutOfStockBooks()
        );
    }
}
