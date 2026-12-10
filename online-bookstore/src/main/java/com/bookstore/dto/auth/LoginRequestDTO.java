
package com.bookstore.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(

        @NotBlank(message = "Email or mobile number is required")
        String loginId,

        @NotBlank(message = "Password is required")
        String password

) {}
