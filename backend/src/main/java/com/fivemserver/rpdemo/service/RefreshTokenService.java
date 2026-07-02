package com.fivemserver.rpdemo.service;

import com.fivemserver.rpdemo.config.AppProperties;
import com.fivemserver.rpdemo.domain.RefreshToken;
import com.fivemserver.rpdemo.domain.User;
import com.fivemserver.rpdemo.exception.UnauthorizedException;
import com.fivemserver.rpdemo.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Manages opaque refresh tokens. The raw value is returned to the caller once
 * (to be set as an httpOnly cookie); only its SHA-256 hash is persisted, so a
 * DB compromise does not expose usable tokens and tokens can be revoked.
 * Tokens are single-use: rotated on every refresh.
 */
@Service
public class RefreshTokenService {

    private final RefreshTokenRepository repository;
    private final AppProperties props;
    private final SecureRandom random = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository repository, AppProperties props) {
        this.repository = repository;
        this.props = props;
    }

    /** Result carrying the raw token (shown once) and its persisted record. */
    public record IssuedToken(String rawValue, RefreshToken record) {
    }

    @Transactional
    public IssuedToken issue(User user) {
        byte[] buf = new byte[48];
        random.nextBytes(buf);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(buf);

        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setTokenHash(hash(raw));
        token.setExpiresAt(Instant.now().plusSeconds(props.getJwt().getRefreshTokenTtlSeconds()));
        token.setRevoked(false);
        repository.save(token);
        return new IssuedToken(raw, token);
    }

    /**
     * Validates and consumes (rotates) a refresh token. The old token is
     * revoked and a fresh one issued. Reuse of an already-rotated token is
     * rejected.
     */
    @Transactional
    public IssuedToken rotate(String rawValue) {
        RefreshToken existing = repository.findByTokenHash(hash(rawValue))
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));
        if (!existing.isActive()) {
            // Possible token theft/replay — revoke the whole family for safety.
            repository.revokeAllForUser(existing.getUser().getId());
            throw new UnauthorizedException("Refresh token is no longer valid");
        }
        existing.setRevoked(true);
        return issue(existing.getUser());
    }

    @Transactional
    public void revoke(String rawValue) {
        repository.findByTokenHash(hash(rawValue)).ifPresent(t -> t.setRevoked(true));
    }

    @Transactional
    public void revokeAllForUser(Long userId) {
        repository.revokeAllForUser(userId);
    }

    public long getRefreshTtlSeconds() {
        return props.getJwt().getRefreshTokenTtlSeconds();
    }

    private String hash(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
