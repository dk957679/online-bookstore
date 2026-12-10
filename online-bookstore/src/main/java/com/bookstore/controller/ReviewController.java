package com.bookstore.controller;

import com.bookstore.dto.review.ReviewRequestDTO;
import com.bookstore.dto.review.ReviewResponseDTO;
import com.bookstore.service.ReviewService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/books/{bookId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ReviewResponseDTO> createReview(
            @PathVariable Long bookId,
            @Valid @RequestBody ReviewRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createReview(bookId, request));
    }

    @PutMapping("/{reviewId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ReviewResponseDTO> updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewRequestDTO request) {

        return ResponseEntity.ok(
                reviewService.updateReview(reviewId, request));
    }

    @DeleteMapping("/{reviewId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deleteMyReview(
            @PathVariable Long reviewId) {

        reviewService.deleteMyReview(reviewId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/books/{bookId}")
    public ResponseEntity<List<ReviewResponseDTO>> getBookReviews(
            @PathVariable Long bookId) {

        return ResponseEntity.ok(
                reviewService.getBookReviews(bookId));
    }

    @GetMapping("/books/{bookId}/summary")
    public ResponseEntity<?> getBookRatingSummary(
            @PathVariable Long bookId) {

        return ResponseEntity.ok(
                reviewService.getBookRatingSummary(bookId));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<ReviewResponseDTO>> getAllReviews() {

        return ResponseEntity.ok(reviewService.getAllReviews());
    }

    @DeleteMapping("/admin/{reviewId}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> adminDeleteReview(
            @PathVariable Long reviewId) {

        reviewService.adminDeleteReview(reviewId);
        return ResponseEntity.noContent().build();
    }
}