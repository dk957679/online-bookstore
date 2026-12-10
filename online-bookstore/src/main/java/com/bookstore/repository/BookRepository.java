
package com.bookstore.repository;

import com.bookstore.projection.StockOverviewProjection;
import org.springframework.data.jpa.repository.Query;
import com.bookstore.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    // Search books by partial title (case-insensitive)
    List<Book> findByTitleContainingIgnoreCase(String title);

    // Search books by partial author name (case-insensitive)
    List<Book> findByAuthorContainingIgnoreCase(String author);

    // Search using both title and author
    List<Book> findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(
            String title, String author);
   // filter book using category ID
    List<Book> findByCategoryId(Long categoryId);
    Page<Book> findAll(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Book b WHERE b.id = :bookId")
    Optional<Book> findByIdForUpdate(@Param("bookId") Long bookId);

    @Query("""
       SELECT b
       FROM Book b
       WHERE b.stockQuantity <= b.lowStockThreshold
       ORDER BY b.stockQuantity ASC
       """)
    List<Book> findLowStockBooks();
    @Query("""
       SELECT
           COUNT(b) AS totalBooks,
           COALESCE(SUM(b.stockQuantity), 0) AS totalStockUnits,
           COALESCE(SUM(
               CASE WHEN b.stockQuantity <= b.lowStockThreshold
                    THEN 1 ELSE 0 END
           ), 0) AS lowStockBooks,
           COALESCE(SUM(
               CASE WHEN b.stockQuantity = 0
                    THEN 1 ELSE 0 END
           ), 0) AS outOfStockBooks
       FROM Book b
       """)
    StockOverviewProjection getStockOverview();
}
