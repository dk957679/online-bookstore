
package com.bookstore.controller;

import com.bookstore.dto.BookPatchDTO;
import com.bookstore.dto.BookRequestDTO;
import com.bookstore.dto.BookResponseDTO;
import com.bookstore.service.BookService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // Get all books
    @GetMapping
    public ResponseEntity<List<BookResponseDTO>> getAllBooks() {
        return ResponseEntity.ok(
                bookService.getAllBooks()
        );
    }

    // Get book by ID
    @GetMapping("/{id}")
    public ResponseEntity<BookResponseDTO> getBookById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                bookService.getBookById(id)
        );
    }

    // Create book
    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BookResponseDTO> addBook(
            @Valid @RequestBody BookRequestDTO dto) {

        BookResponseDTO savedBook = bookService.addBook(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedBook);
    }

    // Full update
    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BookResponseDTO> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookRequestDTO dto) {

        return ResponseEntity.ok(
                bookService.updateBook(id, dto)
        );
    }

    // Partial update
    @PatchMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<BookResponseDTO> patchBook(
            @PathVariable Long id,
            @Valid @RequestBody BookPatchDTO dto) {

        return ResponseEntity.ok(
                bookService.patchBook(id, dto)
        );
    }

    // Delete book
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deleteBook(
            @PathVariable Long id) {

        bookService.deleteBook(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<BookResponseDTO>> searchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author) {

        return ResponseEntity.ok(
                bookService.searchBooks(title, author)
        );
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<BookResponseDTO>> getBooksByCategory(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                bookService.getBooksByCategory(categoryId)
        );
    }

    @GetMapping("/page")
    public ResponseEntity<Page<BookResponseDTO>> getAllBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                bookService.getAllBooks(page, size, sortBy, direction)
        );
    }

}
