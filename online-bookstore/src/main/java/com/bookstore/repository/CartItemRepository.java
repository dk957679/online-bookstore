package com.bookstore.repository;

import com.bookstore.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartIdAndBookId(Long cartId, Long bookId);
    List<CartItem> findAllByCartId(Long cartId);
    Optional<CartItem> findByIdAndCartId(Long cartItemId, Long cartId);
}