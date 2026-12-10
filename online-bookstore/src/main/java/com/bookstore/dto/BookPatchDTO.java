
package com.bookstore.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class BookPatchDTO {

    @Pattern(regexp = ".*\\S.*", message = "Title cannot be blank")
    private String title;

    @Pattern(regexp = ".*\\S.*", message = "Author cannot be blank")
    private String author;

    @Pattern(regexp = ".*\\S.*", message = "ISBN cannot be blank")
    private String isbn;

    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    private BigDecimal price;

    @Min(value = 0, message = "Stock quantity cannot be negative")
    private Integer stockQuantity;

    @Positive(message = "Category ID must be positive")
    private Long categoryId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
