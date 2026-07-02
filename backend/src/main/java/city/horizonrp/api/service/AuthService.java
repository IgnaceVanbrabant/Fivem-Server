package city.horizonrp.api.service;

import city.horizonrp.api.config.SecurityProperties;
import city.horizonrp.api.domain.RefreshToken;
import city.horizonrp.api.domain.Role;
import city.horizonrp.api.domain.User;
import city.horizonrp.api.dto.AuthDtos.LoginRequest;
import city.horizonrp.api.dto.AuthDtos.RegisterRequest;
import city.horizonrp.api.repository.RefreshTokenRepository;
import city.horizonrp.api.repository.RoleRepository;
import city.horizonrp.api.repository.UserRepository;
import city.horizonrp.api.security.JwtService;
import city.horizonrp.api.service.exception.AccountLockedException;
import city.horizonrp.api.service.exception.AuthenticationFailedException;
import city.horizonrp.api.service.exception.ConflictException;
import city.horizonrp.api.service.exception.InvalidRefreshTokenException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SecurityProperties props;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository,
                       RefreshTokenRepository refreshTokenRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, SecurityProperties props) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.props = props;
    }

    /** Result of a successful auth: JWT access token + raw refresh token (for the cookie). */
    public record AuthResult(User user, String accessToken, String rawRefreshToken) {}

    @Transactional
    public AuthResult register(RegisterRequest request) {
        if (userRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new ConflictException("Username is already taken.");
        }
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("An account with this email already exists.");
        }
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email().toLowerCase());
        // BCrypt (strength 12). The raw password is never persisted or logged.
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        Role userRole = roleRepository.findByName(Role.USER)
                .orElseThrow(() -> new IllegalStateException("ROLE_USER missing from database seed"));
        user.getRoles().add(userRole);
        user = userRepository.save(user);
        return issueTokens(user);
    }

    @Transactional
    public AuthResult login(LoginRequest request) {
        Optional<User> maybeUser = userRepository.findByUsernameIgnoreCase(request.usernameOrEmail())
                .or(() -> userRepository.findByEmailIgnoreCase(request.usernameOrEmail()));

        if (maybeUser.isEmpty()) {
            // Burn a bcrypt round anyway so response timing does not reveal
            // whether the account exists.
            passwordEncoder.matches(request.password(),
                    "$2a$12$C6UzMDM.H6dfI/f/IKcEeO7C5xW1lZG9y5uWv1YQb1yQ9uT8fO9tK");
            throw new AuthenticationFailedException();
        }

        User user = maybeUser.get();
        Instant now = Instant.now();

        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(now)) {
            throw new AccountLockedException();
        }

        if (!user.isEnabled() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            registerFailedAttempt(user, now);
            throw new AuthenticationFailedException();
        }

        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        return issueTokens(user);
    }

    /**
     * Refresh token rotation: the presented token is looked up by hash,
     * validated, revoked, and replaced by a new one. If a token that was
     * already rotated is presented again (theft indicator), every session
     * for that user is revoked.
     */
    @Transactional
    public AuthResult refresh(String rawRefreshToken) {
        String hash = jwtService.hashRefreshToken(rawRefreshToken);
        RefreshToken current = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(InvalidRefreshTokenException::new);
        Instant now = Instant.now();

        if (!current.isActive(now)) {
            if (current.getReplacedById() != null) {
                log.warn("Refresh token reuse detected for user id={} — revoking all sessions",
                        current.getUser().getId());
                refreshTokenRepository.revokeAllForUser(current.getUser().getId(), now);
            }
            throw new InvalidRefreshTokenException();
        }

        User user = current.getUser();
        AuthResult result = issueTokens(user);

        RefreshToken replacement = refreshTokenRepository
                .findByTokenHash(jwtService.hashRefreshToken(result.rawRefreshToken()))
                .orElseThrow(); // just persisted in issueTokens
        current.setRevokedAt(now);
        current.setReplacedById(replacement.getId());
        return result;
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHash(jwtService.hashRefreshToken(rawRefreshToken))
                .ifPresent(token -> token.setRevokedAt(Instant.now()));
    }

    public long refreshTokenTtlSeconds() {
        return props.jwt().refreshTokenTtl().toSeconds();
    }

    private void registerFailedAttempt(User user, Instant now) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);
        if (attempts >= props.login().maxFailedAttempts()) {
            user.setLockedUntil(now.plus(props.login().lockoutDuration()));
            user.setFailedLoginAttempts(0);
            log.warn("Account locked after repeated failed logins: userId={}", user.getId());
        }
    }

    private AuthResult issueTokens(User user) {
        List<String> roles = user.getRoles().stream().map(Role::getName).sorted().toList();
        String accessToken = jwtService.issueAccessToken(user.getId(), user.getUsername(), roles);

        String rawRefresh = jwtService.generateRefreshTokenValue();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(jwtService.hashRefreshToken(rawRefresh));
        refreshToken.setExpiresAt(Instant.now().plus(props.jwt().refreshTokenTtl()));
        refreshTokenRepository.save(refreshToken);

        return new AuthResult(user, accessToken, rawRefresh);
    }
}
