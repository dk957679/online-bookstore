
package com.bookstore.dto;

import java.math.BigDecimal;

public class BookResponseDTO {

    private Long id;
    private String title;
    private String author;
    private String isbn;
    private BigDecimal price;
    private Integer stockQuantity;
    private CategorySummaryDTO category;

    public BookResponseDTO(
            Long id,
            String title,
            String author,
            String isbn,
            BigDecimal price,
            Integer stockQuantity,
            CategorySummaryDTO category) {

        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public CategorySummaryDTO getCategory() {
        return category;
    }
}
