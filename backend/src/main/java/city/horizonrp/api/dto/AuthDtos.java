package city.horizonrp.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Auth request/response DTOs. Requests are dedicated records (mass-assignment
 * safe — a client cannot smuggle role/id/enabled fields); responses expose an
 * explicit allow-list of fields only.
 */
public final class AuthDtos {

    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9_]{3,32}$",
                     message = "username must be 3-32 characters (letters, digits, underscore)")
            String username,

            @NotBlank @Email @Size(max = 255)
            String email,

            @NotBlank
            @Size(min = 10, max = 128, message = "password must be 10-128 characters")
            String password
    ) {}

    public record LoginRequest(
            @NotBlank @Size(max = 255) String usernameOrEmail,
            @NotBlank @Size(max = 128) String password
    ) {}

    /** Access token travels in the JSON body; the refresh token only ever in an httpOnly cookie. */
    public record AuthResponse(String accessToken, long expiresInSeconds, UserDtos.UserSelfDto user) {}
}
