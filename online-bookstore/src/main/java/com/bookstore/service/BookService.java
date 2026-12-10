
package com.bookstore.service;

import com.bookstore.dto.*;
import com.bookstore.entity.Book;
import com.bookstore.entity.Category;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CategoryRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    public BookService(
            BookRepository bookRepository,
            CategoryRepository categoryRepository) {

        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
    }

    // Find book by ID
    private Book findBook(Long id) {

        return bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Book not found with ID: " + id
                ));
    }

    // Find category by ID
    private Category findCategory(Long categoryId) {

        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found with ID: " + categoryId
                ));
    }

    // Convert entity to response DTO
    private BookResponseDTO convertToDTO(Book book) {

        CategorySummaryDTO categoryDTO = null;

        if (book.getCategory() != null) {
            categoryDTO = new CategorySummaryDTO(
                    book.getCategory().getId(),
                    book.getCategory().getName()
            );
        }

        return new BookResponseDTO(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPrice(),
                book.getStockQuantity(),
                categoryDTO
        );
    }

    // Get all books
    @Transactional(readOnly = true)
    public List<BookResponseDTO> getAllBooks() {

        return bookRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get book by ID
    @Transactional(readOnly = true)
    public BookResponseDTO getBookById(Long id) {

        return convertToDTO(findBook(id));
    }

    // search book by title or author name logic
    @Transactional(readOnly = true)
    public List<BookResponseDTO> searchBooks(String title, String author) {

        // Remove extra spaces from search parameters
        title = (title == null) ? null : title.trim();
        author = (author == null) ? null : author.trim();

        // Treat empty strings as missing parameters
        if (title != null && title.isEmpty()) {
            title = null;
        }

        if (author != null && author.isEmpty()) {
            author = null;
        }

        // At least one search parameter is required
        if (title == null && author == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please provide a title or author to search"
            );
        }

        List<Book> books;

        // Search by title and author together
        if (title != null && author != null) {
            books = bookRepository
                    .findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(
                            title, author
                    );
        }
        // Search only by title
        else if (title != null) {
            books = bookRepository.findByTitleContainingIgnoreCase(title);
        }
        // Search only by author
        else {
            books = bookRepository.findByAuthorContainingIgnoreCase(author);
        }

        // Convert Book entities into response DTOs
        return books.stream()
                .map(this::convertToDTO)
                .toList();
    }

    // filter book by category ID/category logic
    @Transactional(readOnly = true)
    public List<BookResponseDTO> getBooksByCategory(Long categoryId) {

        // Check whether the category exists
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Category not found with ID: " + categoryId
            );
        }

        // Fetch books belonging to the selected category
        List<Book> books = bookRepository.findByCategoryId(categoryId);

        // Convert entities into response DTOs
        return books.stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Create book
    public BookResponseDTO addBook(BookRequestDTO dto) {

        Category category = findCategory(dto.getCategoryId());

        Book book = new Book();

        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setPrice(dto.getPrice());
        book.setStockQuantity(dto.getStockQuantity());
        book.setCategory(category);

        Book savedBook = bookRepository.save(book);

        return convertToDTO(savedBook);
    }

    // Full update
    public BookResponseDTO updateBook(Long id, BookRequestDTO dto) {

        Book existingBook = findBook(id);

        Category category = findCategory(dto.getCategoryId());

        existingBook.setTitle(dto.getTitle());
        existingBook.setAuthor(dto.getAuthor());
        existingBook.setIsbn(dto.getIsbn());
        existingBook.setPrice(dto.getPrice());
        existingBook.setStockQuantity(dto.getStockQuantity());
        existingBook.setCategory(category);

        Book updatedBook = bookRepository.save(existingBook);

        return convertToDTO(updatedBook);
    }

    // Partial update
    public BookResponseDTO patchBook(Long id, BookPatchDTO dto) {

        Book existingBook = findBook(id);

        if (dto.getTitle() != null) {
            existingBook.setTitle(dto.getTitle());
        }

        if (dto.getAuthor() != null) {
            existingBook.setAuthor(dto.getAuthor());
        }

        if (dto.getIsbn() != null) {
            existingBook.setIsbn(dto.getIsbn());
        }

        if (dto.getPrice() != null) {
            existingBook.setPrice(dto.getPrice());
        }

        if (dto.getStockQuantity() != null) {
            existingBook.setStockQuantity(dto.getStockQuantity());
        }

        if (dto.getCategoryId() != null) {
            Category category = findCategory(dto.getCategoryId());
            existingBook.setCategory(category);
        }

        Book updatedBook = bookRepository.save(existingBook);

        return convertToDTO(updatedBook);
    }

    // Delete book
    public void deleteBook(Long id) {

        Book existingBook = findBook(id);

        bookRepository.delete(existingBook);
    }

   // pagination and sorting logic
    @Transactional(readOnly = true)
    public Page<BookResponseDTO> getAllBooks(
            int page,
            int size,
            String sortBy,
            String direction) {

        // Validate pagination values
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100"
            );
        }

        // Allow only valid Book entity fields for sorting
        List<String> allowedFields = List.of(
                "id", "title", "author", "price", "stockQuantity"
        );

        if (!allowedFields.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sort field: " + sortBy
            );
        }

        // Determine sorting direction
        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sort direction must be ASC or DESC"
            );
        }

        // Create pagination and sorting configuration
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        // Fetch one page of books
        Page<Book> bookPage = bookRepository.findAll(pageable);

        // Convert entities into response DTOs
        return bookPage.map(this::convertToDTO);
    }


}
