package city.horizonrp.api.web;

import city.horizonrp.api.config.SecurityProperties;
import city.horizonrp.api.dto.AuthDtos.AuthResponse;
import city.horizonrp.api.dto.AuthDtos.LoginRequest;
import city.horizonrp.api.dto.AuthDtos.RegisterRequest;
import city.horizonrp.api.dto.UserDtos.UserSelfDto;
import city.horizonrp.api.security.JwtService;
import city.horizonrp.api.service.AuthService;
import city.horizonrp.api.service.exception.InvalidRefreshTokenException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Registration, login, token refresh and logout")
public class AuthController {

    static final String REFRESH_COOKIE = "hrz_refresh";

    private final AuthService authService;
    private final JwtService jwtService;
    private final SecurityProperties props;

    public AuthController(AuthService authService, JwtService jwtService, SecurityProperties props) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.props = props;
    }

    @PostMapping("/register")
    @Operation(summary = "Create an account (rate limited per IP)")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return respondWithTokens(authService.register(request), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    @Operation(summary = "Sign in with username/email + password (rate limited, lockout after repeated failures)")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return respondWithTokens(authService.login(request), HttpStatus.OK);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate the refresh cookie and mint a new access token")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletRequest request) {
        // CSRF hardening for the one cookie-based state-changing endpoint:
        // the cookie is SameSite=Strict, and on top of that we reject any
        // cross-origin request whose Origin header is present but unknown.
        rejectForeignOrigin(request);
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }
        return respondWithTokens(authService.refresh(refreshToken), HttpStatus.OK);
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke the refresh token and clear the cookie")
    public ResponseEntity<Void> logout(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletRequest request) {
        rejectForeignOrigin(request);
        authService.logout(refreshToken);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, expiredRefreshCookie().toString())
                .build();
    }

    private ResponseEntity<AuthResponse> respondWithTokens(AuthService.AuthResult result, HttpStatus status) {
        ResponseCookie cookie = refreshCookie(result.rawRefreshToken(), authService.refreshTokenTtlSeconds());
        AuthResponse body = new AuthResponse(
                result.accessToken(),
                jwtService.accessTokenTtlSeconds(),
                UserSelfDto.from(result.user()));
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(body);
    }

    /**
     * httpOnly + SameSite=Strict + path-scoped so the refresh token is never
     * readable from JS and never sent on cross-site requests. Secure flag is
     * driven by config (true behind HTTPS).
     */
    private ResponseCookie refreshCookie(String value, long maxAgeSeconds) {
        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(props.secureCookies())
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(maxAgeSeconds)
                .build();
    }

    private ResponseCookie expiredRefreshCookie() {
        return refreshCookie("", 0);
    }

    private void rejectForeignOrigin(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        if (origin != null && !origin.equals(props.corsAllowedOrigin())) {
            throw new InvalidRefreshTokenException();
        }
    }
}
