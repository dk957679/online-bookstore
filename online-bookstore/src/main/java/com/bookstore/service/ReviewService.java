package com.bookstore.service;

import com.bookstore.dto.review.*;
import com.bookstore.entity.*;
import com.bookstore.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            BookRepository bookRepository,
            UserRepository userRepository,
            OrderRepository orderRepository) {

        this.reviewRepository = reviewRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    private AppUser getCurrentUser() {

        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email = ((UserDetails) principal).getUsername();

        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    @Transactional
    public ReviewResponseDTO createReview(
            Long bookId,
            ReviewRequestDTO request) {

        AppUser user = getCurrentUser();

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Book not found"));

        if (!orderRepository.hasPurchasedBook(user.getId(), bookId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can review only books you have successfully purchased");
        }

        if (reviewRepository.existsByBookIdAndUserId(bookId, user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already reviewed this book");
        }

        Review review = new Review();
        review.setBook(book);
        review.setUser(user);
        review.setRating(request.rating());
        review.setComment(request.comment());

        return convertToDTO(reviewRepository.save(review));
    }

    @Transactional
    public ReviewResponseDTO updateReview(
            Long reviewId,
            ReviewRequestDTO request) {

        AppUser user = getCurrentUser();

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        if (!review.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update another customer's review");
        }

        review.setRating(request.rating());
        review.setComment(request.comment());

        return convertToDTO(reviewRepository.save(review));
    }

    @Transactional
    public void deleteMyReview(Long reviewId) {

        AppUser user = getCurrentUser();

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        if (!review.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot delete another customer's review");
        }

        reviewRepository.delete(review);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponseDTO> getBookReviews(Long bookId) {

        if (!bookRepository.existsById(bookId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Book not found");
        }

        return reviewRepository
                .findAllByBookIdOrderByCreatedAtDesc(bookId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookRatingSummaryDTO getBookRatingSummary(Long bookId) {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Book not found"));

        Double averageRating =
                reviewRepository.getAverageRatingByBookId(bookId);

        Long totalReviews = reviewRepository.countByBookId(bookId);

        return new BookRatingSummaryDTO(
                book.getId(),
                book.getTitle(),
                averageRating == null ? 0.0 : averageRating,
                totalReviews
        );
    }

    @Transactional(readOnly = true)
    public List<ReviewResponseDTO> getAllReviews() {

        return reviewRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional
    public void adminDeleteReview(Long reviewId) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        reviewRepository.delete(review);
    }

    private ReviewResponseDTO convertToDTO(Review review) {

        return new ReviewResponseDTO(
                review.getId(),
                review.getBook().getId(),
                review.getBook().getTitle(),
                review.getUser().getId(),
                review.getUser().getName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}