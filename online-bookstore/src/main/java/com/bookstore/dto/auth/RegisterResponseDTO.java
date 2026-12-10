
package com.bookstore.dto.auth;

import com.bookstore.entity.UserRole;

public record RegisterResponseDTO(
        Long id,
        String name,
        String email,
        String mobileNumber,
        UserRole role
) {}
