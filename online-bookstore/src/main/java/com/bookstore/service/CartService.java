package com.bookstore.service;

import com.bookstore.dto.cart.UpdateCartItemRequestDTO;
import com.bookstore.dto.cart.AddToCartRequestDTO;
import com.bookstore.dto.cart.CartItemResponseDTO;
import com.bookstore.dto.cart.CartResponseDTO;
import com.bookstore.entity.AppUser;
import com.bookstore.entity.Book;
import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CartItemRepository;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            BookRepository bookRepository,
            UserRepository userRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public CartResponseDTO getMyCart() {

        // Get authenticated customer email from JWT authentication
        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email = ((UserDetails) principal).getUsername();

        // Find customer
        AppUser user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // Find customer's cart
        Cart cart = cartRepository
                .findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Shopping cart not found"
                ));

        // Return cart details
        return getCartResponse(cart);
    }

    public CartResponseDTO addBookToCart(AddToCartRequestDTO dto) {

        // 1. Get authenticated user's email from SecurityContext
        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email = ((UserDetails) principal).getUsername();

        // 2. Find the customer
        AppUser user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // 3. Find the book
        Book book = bookRepository
                .findById(dto.bookId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Book not found"
                ));

        // 4. Check available stock
        if (book.getStockQuantity() == null ||
                book.getStockQuantity() < dto.quantity()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested quantity exceeds available stock"
            );
        }

        // 5. Find existing cart or create a new one
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        // 6. Check whether the book already exists in the cart
        CartItem cartItem = cartItemRepository
                .findByCartIdAndBookId(cart.getId(), book.getId())
                .orElse(null);

        if (cartItem != null) {

            // Calculate the updated quantity
            int updatedQuantity =
                    cartItem.getQuantity() + dto.quantity();

            // Validate updated quantity against available stock
            if (updatedQuantity > book.getStockQuantity()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Total cart quantity exceeds available stock"
                );
            }

            cartItem.setQuantity(updatedQuantity);

        } else {

            // Create a new cart item
            cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setBook(book);
            cartItem.setQuantity(dto.quantity());
        }

        cartItemRepository.save(cartItem);

        // 7. Return updated cart
        return getCartResponse(cart);
    }

    private CartResponseDTO getCartResponse(Cart cart) {

        List<CartItemResponseDTO> items = cartItemRepository
                .findAllByCartId(cart.getId())
                .stream()
                .map(item -> {

                    Book book = item.getBook();

                    BigDecimal subtotal = book.getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()));

                    return new CartItemResponseDTO(
                            item.getId(),
                            book.getId(),
                            book.getTitle(),
                            book.getAuthor(),
                            book.getPrice(),
                            item.getQuantity(),
                            subtotal
                    );
                })
                .toList();

        BigDecimal totalPrice = items.stream()
                .map(CartItemResponseDTO::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalItems = items.stream()
                .mapToInt(CartItemResponseDTO::quantity)
                .sum();

        return new CartResponseDTO(
                cart.getId(),
                cart.getUser().getId(),
                items,
                totalItems,
                totalPrice
        );
    }

    public CartResponseDTO updateCartItemQuantity(
            Long cartItemId,
            UpdateCartItemRequestDTO dto) {

        // 1. Get authenticated customer email
        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email = ((UserDetails) principal).getUsername();

        // 2. Find customer
        AppUser user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // 3. Find customer's cart
        Cart cart = cartRepository
                .findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Shopping cart not found"
                ));

        // 4. Find cart item belonging to this customer's cart
        CartItem cartItem = cartItemRepository
                .findByIdAndCartId(cartItemId, cart.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart item not found"
                ));

        // 5. Check available stock
        Book book = cartItem.getBook();

        if (book.getStockQuantity() == null ||
                dto.quantity() > book.getStockQuantity()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested quantity exceeds available stock"
            );
        }

        // 6. Update quantity
        cartItem.setQuantity(dto.quantity());

        cartItemRepository.save(cartItem);

        // 7. Return updated cart
        return getCartResponse(cart);
    }

    public CartResponseDTO removeCartItem(Long cartItemId) {

        // 1. Get authenticated customer email
        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email = ((UserDetails) principal).getUsername();

        // 2. Find customer
        AppUser user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // 3. Find customer's cart
        Cart cart = cartRepository
                .findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Shopping cart not found"
                ));

        // 4. Find cart item belonging to customer's cart
        CartItem cartItem = cartItemRepository
                .findByIdAndCartId(cartItemId, cart.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart item not found"
                ));

        // 5. Remove the selected item
        cartItemRepository.delete(cartItem);

        // 6. Return updated cart
        return getCartResponse(cart);
    }
    public CartResponseDTO clearCart() {

        // 1. Get authenticated customer email
        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email = ((UserDetails) principal).getUsername();

        // 2. Find customer
        AppUser user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // 3. Find customer's cart
        Cart cart = cartRepository
                .findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Shopping cart not found"
                ));

        // 4. Delete all items from the cart
        cartItemRepository.deleteAll(
                cartItemRepository.findAllByCartId(cart.getId())
        );

        // 5. Return empty cart
        return getCartResponse(cart);
    }
}