package com.fivemserver.rpdemo.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Registration payload. Dedicated request DTO — clients cannot set role, id,
 * enabled or any privileged field (mass-assignment protection).
 */
public record RegisterRequest(
        @NotBlank
        @Size(min = 3, max = 32)
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "username may only contain letters, digits and underscores")
        String username,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(min = 10, max = 128, message = "password must be at least 10 characters")
        String password,

        @Size(max = 64)
        String displayName
) {
}
