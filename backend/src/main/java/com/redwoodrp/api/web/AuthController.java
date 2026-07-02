package com.redwoodrp.api.web;

import com.redwoodrp.api.dto.AuthDtos.AuthResponse;
import com.redwoodrp.api.dto.AuthDtos.LoginRequest;
import com.redwoodrp.api.dto.AuthDtos.RegisterRequest;
import com.redwoodrp.api.security.AuthenticatedUser;
import com.redwoodrp.api.repository.UserRepository;
import com.redwoodrp.api.service.ApiException;
import com.redwoodrp.api.service.AuthRateLimiter;
import com.redwoodrp.api.service.AuthService;
import com.redwoodrp.api.service.AuthService.TokenPair;
import com.redwoodrp.api.service.DtoMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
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
public class AuthController {
    private static final String REFRESH_COOKIE = "refresh_token";

    private final AuthService authService;
    private final AuthRateLimiter rateLimiter;
    private final UserRepository userRepository;
    private final DtoMapper mapper;
    private final boolean secureCookie;

    public AuthController(
            AuthService authService,
            AuthRateLimiter rateLimiter,
            UserRepository userRepository,
            DtoMapper mapper,
            @Value("${app.cookies.secure}") boolean secureCookie) {
        this.authService = authService;
        this.rateLimiter = rateLimiter;
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.secureCookie = secureCookie;
    }

    @PostMapping("/register")
    ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request, HttpServletRequest servletRequest) {
        rateLimiter.check("register:" + clientKey(servletRequest, request.email()));
        return withRefreshCookie(authService.register(request));
    }

    @PostMapping("/login")
    ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        rateLimiter.check("login:" + clientKey(servletRequest, request.email()));
        return withRefreshCookie(authService.login(request));
    }

    @PostMapping("/refresh")
    ResponseEntity<AuthResponse> refresh(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Missing refresh token");
        }
        return withRefreshCookie(authService.refresh(refreshToken));
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            authService.logout(refreshToken);
        }
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, expiredCookie().toString()).build();
    }

    @GetMapping("/me")
    ResponseEntity<?> me(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(mapper.toSelfDto(userRepository.findById(user.id())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"))));
    }

    private ResponseEntity<AuthResponse> withRefreshCookie(TokenPair tokenPair) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie(tokenPair.refreshToken()).toString())
                .body(tokenPair.response());
    }

    private ResponseCookie refreshCookie(String value) {
        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(Duration.ofDays(14))
                .build();
    }

    private ResponseCookie expiredCookie() {
        return ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(Duration.ZERO)
                .build();
    }

    private String clientKey(HttpServletRequest request, String email) {
        return request.getRemoteAddr() + ":" + email.toLowerCase();
    }
}
