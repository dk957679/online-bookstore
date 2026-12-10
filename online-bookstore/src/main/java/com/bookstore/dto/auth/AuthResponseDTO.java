
package com.bookstore.dto.auth;

import com.bookstore.entity.UserRole;

public record AuthResponseDTO(
        String token,
        String tokenType,
        long expiresIn,
        Long userId,
        String name,
        String email,
        UserRole role
) {}
