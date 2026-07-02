package com.fivemserver.rpdemo.service;

import com.fivemserver.rpdemo.config.AppProperties;
import com.fivemserver.rpdemo.domain.Role;
import com.fivemserver.rpdemo.domain.RoleName;
import com.fivemserver.rpdemo.domain.User;
import com.fivemserver.rpdemo.dto.auth.AuthResponse;
import com.fivemserver.rpdemo.dto.auth.LoginRequest;
import com.fivemserver.rpdemo.dto.auth.RegisterRequest;
import com.fivemserver.rpdemo.dto.user.UserSelfDTO;
import com.fivemserver.rpdemo.exception.ConflictException;
import com.fivemserver.rpdemo.exception.UnauthorizedException;
import com.fivemserver.rpdemo.repository.RoleRepository;
import com.fivemserver.rpdemo.repository.UserRepository;
import com.fivemserver.rpdemo.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AppProperties props;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       RefreshTokenService refreshTokenService,
                       AppProperties props) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.props = props;
    }

    /** Bundles the auth response with the raw refresh token (set as a cookie). */
    public record AuthResult(AuthResponse response, String refreshToken, long refreshTtlSeconds) {
    }

    @Transactional
    public AuthResult register(RegisterRequest request) {
        if (userRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new ConflictException("Username is already taken");
        }
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Email is already registered");
        }

        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new IllegalStateException("ROLE_USER not seeded"));

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        // Never store plaintext — BCrypt hash only.
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setDisplayName(request.displayName() == null || request.displayName().isBlank()
                ? request.username() : request.displayName());
        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        user.setRoles(roles);
        userRepository.save(user);

        log.info("Registered new user id={} username={}", user.getId(), user.getUsername());
        return buildAuthResult(user);
    }

    @Transactional
    public AuthResult login(LoginRequest request) {
        User user = userRepository.findByUsername(request.usernameOrEmail())
                .or(() -> userRepository.findByEmailIgnoreCase(request.usernameOrEmail()))
                .orElse(null);

        // Uniform failure handling — don't reveal whether the account exists.
        if (user == null) {
            throw new UnauthorizedException("Invalid credentials");
        }
        if (user.getLockoutUntil() != null && user.getLockoutUntil().isAfter(Instant.now())) {
            throw new UnauthorizedException("Account temporarily locked. Try again later.");
        }
        if (!user.isEnabled()) {
            throw new UnauthorizedException("Invalid credentials");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            registerFailedAttempt(user);
            throw new UnauthorizedException("Invalid credentials");
        }

        // Success — reset the failed-attempt counter and lockout.
        user.setFailedLoginAttempts(0);
        user.setLockoutUntil(null);
        return buildAuthResult(user);
    }

    private void registerFailedAttempt(User user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);
        int max = props.getSecurity().getMaxFailedLogins();
        if (attempts >= max) {
            // Exponential backoff: window doubles for each lockout beyond the threshold.
            long base = props.getSecurity().getLockoutSeconds();
            int over = attempts - max;
            long window = base * (long) Math.pow(2, Math.min(over, 5));
            user.setLockoutUntil(Instant.now().plusSeconds(window));
            log.warn("Account id={} locked for {}s after {} failed attempts",
                    user.getId(), window, attempts);
        }
    }

    private AuthResult buildAuthResult(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        RefreshTokenService.IssuedToken refresh = refreshTokenService.issue(user);
        AuthResponse response = AuthResponse.bearer(
                accessToken, jwtService.getAccessTokenTtlSeconds(), UserSelfDTO.from(user));
        return new AuthResult(response, refresh.rawValue(), refreshTokenService.getRefreshTtlSeconds());
    }

    /** Rotates the refresh token and issues a new access token. */
    @Transactional
    public AuthResult refresh(String rawRefreshToken) {
        RefreshTokenService.IssuedToken rotated = refreshTokenService.rotate(rawRefreshToken);
        User user = rotated.record().getUser();
        String accessToken = jwtService.generateAccessToken(user);
        AuthResponse response = AuthResponse.bearer(
                accessToken, jwtService.getAccessTokenTtlSeconds(), UserSelfDTO.from(user));
        return new AuthResult(response, rotated.rawValue(), refreshTokenService.getRefreshTtlSeconds());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            refreshTokenService.revoke(rawRefreshToken);
        }
    }
}
