
package com.bookstore.controller;

import com.bookstore.dto.BookRequestDTO;
import com.bookstore.dto.BookResponseDTO;
import com.bookstore.service.BookService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    private final String validBookJson = """
        {
            "title": "Java Programming",
            "author": "James Gosling",
            "isbn": "9781234567890",
            "price": 950.00,
            "stockQuantity": 20,
            "categoryId": 1
        }
        """;

    @Test
    void createBookShouldReturn201() throws Exception {

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBookJson))
                .andExpect(status().isCreated());

        verify(bookService).addBook(any(BookRequestDTO.class));
    }

    @Test
    void createBookWithInvalidDataShouldReturn400() throws Exception {

        String invalidJson = """
            {
                "title": "",
                "author": "",
                "isbn": "",
                "price": 0,
                "stockQuantity": -1,
                "categoryId": null
            }
            """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(bookService, never()).addBook(any());
    }

    @Test
    void getAllBooksShouldReturn200() throws Exception {

        when(bookService.getAllBooks()).thenReturn(List.of());

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(bookService).getAllBooks();
    }

    @Test
    void getBookByIdShouldReturn200() throws Exception {

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk());

        verify(bookService).getBookById(1L);
    }

    @Test
    void updateBookShouldReturn200() throws Exception {

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBookJson))
                .andExpect(status().isOk());

        verify(bookService).updateBook(
                eq(1L),
                any(BookRequestDTO.class)
        );
    }

    @Test
    void patchBookShouldReturn200() throws Exception {

        String patchJson = """
            {
                "price": 950.00,
                "title": "Updated Java Programming"
            }
            """;

        mockMvc.perform(patch("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchJson))
                .andExpect(status().isOk());

        verify(bookService).patchBook(eq(1L), any());
    }

    @Test
    void deleteBookShouldReturn204() throws Exception {

        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent());

        verify(bookService).deleteBook(1L);
    }

    @Test
    void searchBooksShouldReturn200() throws Exception {

        when(bookService.searchBooks("Java", null))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/books/search")
                        .param("title", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(bookService).searchBooks("Java", null);
    }

    @Test
    void getBooksByCategoryShouldReturn200() throws Exception {

        when(bookService.getBooksByCategory(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/books/category/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(bookService).getBooksByCategory(1L);
    }

    @Test
    void getBooksWithPaginationShouldReturn200() throws Exception {

        Page<BookResponseDTO> emptyPage =
                new PageImpl<>(List.of());

        when(bookService.getAllBooks(0, 10, "id", "asc"))
                .thenReturn(emptyPage);

        mockMvc.perform(get("/api/books/page")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "id")
                        .param("direction", "asc"))
                .andExpect(status().isOk());

        verify(bookService).getAllBooks(0, 10, "id", "asc");
    }
}
