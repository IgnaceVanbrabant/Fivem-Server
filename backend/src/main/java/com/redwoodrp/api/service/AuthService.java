package com.redwoodrp.api.service;

import com.redwoodrp.api.domain.AppUser;
import com.redwoodrp.api.domain.RefreshToken;
import com.redwoodrp.api.domain.Role;
import com.redwoodrp.api.domain.RoleName;
import com.redwoodrp.api.dto.AuthDtos.AuthResponse;
import com.redwoodrp.api.dto.AuthDtos.LoginRequest;
import com.redwoodrp.api.dto.AuthDtos.RegisterRequest;
import com.redwoodrp.api.repository.RefreshTokenRepository;
import com.redwoodrp.api.repository.RoleRepository;
import com.redwoodrp.api.repository.UserRepository;
import com.redwoodrp.api.security.JwtProperties;
import com.redwoodrp.api.security.JwtService;
import com.redwoodrp.api.security.TokenHashing;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private static final int LOCKOUT_THRESHOLD = 5;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final DtoMapper mapper;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            JwtProperties jwtProperties,
            DtoMapper mapper) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.mapper = mapper;
    }

    @Transactional
    public TokenPair register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        Role role = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Default role is missing"));
        AppUser user = new AppUser(
                request.email().toLowerCase(),
                passwordEncoder.encode(request.password()),
                request.displayName());
        user.addRole(role);
        userRepository.save(user);
        return issueTokenPair(user);
    }

    @Transactional
    public TokenPair login(LoginRequest request) {
        AppUser user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now())) {
            throw new ApiException(HttpStatus.LOCKED, "Account temporarily locked");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            int nextFailures = user.getFailedLoginAttempts() + 1;
            Instant lockedUntil = nextFailures >= LOCKOUT_THRESHOLD
                    ? Instant.now().plusSeconds((long) Math.pow(2, nextFailures - LOCKOUT_THRESHOLD) * 60)
                    : null;
            user.recordFailedLogin(lockedUntil);
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        user.clearLoginFailures();
        return issueTokenPair(user);
    }

    @Transactional
    public TokenPair refresh(String rawRefreshToken) {
        RefreshToken existing = refreshTokenRepository.findByTokenHash(TokenHashing.sha256(rawRefreshToken))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        if (existing.getRevokedAt() != null || existing.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
        }
        existing.revoke();
        return issueTokenPair(existing.getUser());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenRepository.findByTokenHash(TokenHashing.sha256(rawRefreshToken)).ifPresent(RefreshToken::revoke);
    }

    private TokenPair issueTokenPair(AppUser user) {
        String refreshToken = generateOpaqueToken();
        refreshTokenRepository.save(new RefreshToken(
                user,
                TokenHashing.sha256(refreshToken),
                Instant.now().plusSeconds(jwtProperties.refreshTokenDays() * 24 * 60 * 60)));
        AuthResponse response = new AuthResponse(jwtService.createAccessToken(user), mapper.toSelfDto(user));
        return new TokenPair(response, refreshToken);
    }

    private String generateOpaqueToken() {
        byte[] bytes = new byte[64];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public record TokenPair(AuthResponse response, String refreshToken) {
    }
}
