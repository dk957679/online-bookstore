package com.bookstore.controller;

import com.bookstore.dto.cart.UpdateCartItemRequestDTO;
import com.bookstore.dto.cart.AddToCartRequestDTO;
import com.bookstore.dto.cart.CartResponseDTO;
import com.bookstore.service.CartService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@PreAuthorize("hasRole('CUSTOMER')")
@SecurityRequirement(name = "bearerAuth")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponseDTO> addBookToCart(
            @Valid @RequestBody AddToCartRequestDTO dto) {

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(cartService.addBookToCart(dto));
    }

    @GetMapping
    public ResponseEntity<CartResponseDTO> getMyCart() {

        return ResponseEntity.ok(
                cartService.getMyCart()
        );
    }
    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<CartResponseDTO> updateCartItemQuantity(
            @PathVariable Long cartItemId,
            @Valid @RequestBody UpdateCartItemRequestDTO dto) {

        return ResponseEntity.ok(
                cartService.updateCartItemQuantity(cartItemId, dto)
        );
    }
    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<CartResponseDTO> removeCartItem(
            @PathVariable Long cartItemId) {

        return ResponseEntity.ok(
                cartService.removeCartItem(cartItemId)
        );
    }

    @DeleteMapping
    public ResponseEntity<CartResponseDTO> clearCart() {

        return ResponseEntity.ok(
                cartService.clearCart()
        );
    }

}