package com.bookstore.repository;

import com.bookstore.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Optional<Review> findByBookIdAndUserId(Long bookId, Long userId);

    List<Review> findAllByBookIdOrderByCreatedAtDesc(Long bookId);

    List<Review> findAllByOrderByCreatedAtDesc();

    boolean existsByBookIdAndUserId(Long bookId, Long userId);

    Double findAverageRatingByBookId(Long bookId);

    long countByBookId(Long bookId);

    @Query("""
    SELECT AVG(r.rating)
    FROM Review r
    WHERE r.book.id = :bookId
    """)
    Double getAverageRatingByBookId(@Param("bookId") Long bookId);
}