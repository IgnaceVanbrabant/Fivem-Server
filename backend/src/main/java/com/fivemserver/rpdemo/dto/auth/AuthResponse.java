package com.fivemserver.rpdemo.dto.auth;

import com.fivemserver.rpdemo.dto.user.UserSelfDTO;

/**
 * Login/refresh response. The refresh token is NOT in the body — it is set as
 * an httpOnly, Secure, SameSite=Strict cookie by the controller.
 */
public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        UserSelfDTO user
) {
    public static AuthResponse bearer(String accessToken, long expiresInSeconds, UserSelfDTO user) {
        return new AuthResponse(accessToken, "Bearer", expiresInSeconds, user);
    }
}
