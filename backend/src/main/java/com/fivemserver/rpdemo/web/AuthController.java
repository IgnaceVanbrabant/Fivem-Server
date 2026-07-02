package com.fivemserver.rpdemo.web;

import com.fivemserver.rpdemo.config.AppProperties;
import com.fivemserver.rpdemo.dto.auth.AuthResponse;
import com.fivemserver.rpdemo.dto.auth.LoginRequest;
import com.fivemserver.rpdemo.dto.auth.RegisterRequest;
import com.fivemserver.rpdemo.dto.user.UserSelfDTO;
import com.fivemserver.rpdemo.security.AuthenticatedUser;
import com.fivemserver.rpdemo.service.AuthService;
import com.fivemserver.rpdemo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final AppProperties props;

    public AuthController(AuthService authService, UserService userService, AppProperties props) {
        this.authService = authService;
        this.userService = userService;
        this.props = props;
    }

    @Operation(summary = "Register a new user account")
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return respondWithSession(authService.register(request));
    }

    @Operation(summary = "Log in with username/email + password")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return respondWithSession(authService.login(request));
    }

    @Operation(summary = "Rotate the refresh cookie and obtain a fresh access token")
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = "${app.security.refresh-cookie-name:rp_refresh}", required = false) String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(401).build();
        }
        return respondWithSession(authService.refresh(refreshToken));
    }

    @Operation(summary = "Log out and revoke the current refresh token")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = "${app.security.refresh-cookie-name:rp_refresh}", required = false) String refreshToken) {
        authService.logout(refreshToken);
        ResponseCookie cleared = baseCookie("", 0).build();
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cleared.toString())
                .build();
    }

    @Operation(summary = "Get the currently authenticated user")
    @GetMapping("/me")
    public UserSelfDTO me(@AuthenticationPrincipal AuthenticatedUser principal) {
        return userService.getSelf(principal.id());
    }

    private ResponseEntity<AuthResponse> respondWithSession(AuthService.AuthResult result) {
        ResponseCookie cookie = baseCookie(result.refreshToken(), result.refreshTtlSeconds()).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(result.response());
    }

    /**
     * Refresh cookie: httpOnly (JS cannot read it), Secure (HTTPS only),
     * SameSite=Strict (not sent cross-site), scoped to the auth path.
     */
    private ResponseCookie.ResponseCookieBuilder baseCookie(String value, long maxAgeSeconds) {
        return ResponseCookie.from(props.getSecurity().getRefreshCookieName(), value)
                .httpOnly(true)
                .secure(props.getSecurity().isCookieSecure())
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(maxAgeSeconds);
    }
}
