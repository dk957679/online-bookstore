package com.bookstore.controller;

import com.bookstore.dto.inventory.*;
import com.bookstore.service.InventoryAlertService;
import com.bookstore.service.InventoryService;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/admin/inventory")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
public class AdminInventoryController {

    private final InventoryService inventoryService;
    private final InventoryAlertService inventoryAlertService;

    public AdminInventoryController(
            InventoryService inventoryService,InventoryAlertService inventoryAlertService) {
        this.inventoryService = inventoryService;
        this.inventoryAlertService = inventoryAlertService;
    }

    // Increase or decrease stock
    @PatchMapping("/books/{bookId}/stock")
    public ResponseEntity<InventoryMovementResponseDTO> adjustStock(
            @PathVariable Long bookId,
            @Valid @RequestBody StockAdjustmentRequestDTO request) {

        return ResponseEntity.ok(
                inventoryService.adjustStock(bookId, request)
        );
    }

    // Update low-stock threshold
    @PatchMapping("/books/{bookId}/low-stock-threshold")
    public ResponseEntity<LowStockResponseDTO> updateThreshold(
            @PathVariable Long bookId,
            @Valid @RequestBody UpdateLowStockThresholdDTO request) {

        return ResponseEntity.ok(
                inventoryService.updateLowStockThreshold(
                        bookId,
                        request
                )
        );
    }

    // View low-stock books
    @GetMapping("/low-stock")
    public ResponseEntity<List<LowStockResponseDTO>> getLowStockBooks() {

        return ResponseEntity.ok(
                inventoryService.getLowStockBooks()
        );
    }

    // View movement history for one book
    @GetMapping("/books/{bookId}/movements")
    public ResponseEntity<List<InventoryMovementResponseDTO>>
    getBookMovements(@PathVariable Long bookId) {

        return ResponseEntity.ok(
                inventoryService.getBookMovements(bookId)
        );
    }

    @GetMapping("/books/{bookId}/movements/page")
    public ResponseEntity<Page<InventoryMovementResponseDTO>>
    getBookMovementsWithPagination(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        return ResponseEntity.ok(
                inventoryService.getBookMovementsWithPagination(
                        bookId, page, size, sortBy, direction));
    }

    @GetMapping("/movements/page")
    public ResponseEntity<Page<InventoryMovementResponseDTO>>
    getAllMovementsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        return ResponseEntity.ok(
                inventoryService.getAllMovementsWithPagination(
                        page, size, sortBy, direction));
    }

    @GetMapping("/overview")
    public ResponseEntity<StockOverviewResponseDTO> getStockOverview() {
        return ResponseEntity.ok(inventoryService.getStockOverview());
    }
    @GetMapping("/alerts/page")
    public ResponseEntity<Page<InventoryAlertResponseDTO>> getAlerts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "desc") String direction) {

        return ResponseEntity.ok(
                inventoryAlertService.getAlerts(page, size, direction)
        );
    }

    @PostMapping("/alerts/scan")
    public ResponseEntity<LowStockScanResponseDTO> scanLowStockBooks() {

        return ResponseEntity.ok(
                inventoryAlertService.scanLowStockBooks()
        );
    }
}