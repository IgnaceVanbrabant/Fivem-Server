package city.horizonrp.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private LoginProtectionService loginProtection;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        SecurityProperties props = new SecurityProperties(
                new SecurityProperties.Jwt("c2VjcmV0", Duration.ofMinutes(15), Duration.ofDays(14), "test"),
                "http://localhost:3000", false,
                new SecurityProperties.Login(5, Duration.ofMinutes(15)));
        authService = new AuthService(userRepository, roleRepository, refreshTokenRepository,
                passwordEncoder, jwtService, props, loginProtection);
        lenient().when(jwtService.generateRefreshTokenValue()).thenReturn("raw-refresh");
        lenient().when(jwtService.hashRefreshToken(anyString())).thenAnswer(inv -> "hash:" + inv.getArgument(0));
        lenient().when(jwtService.issueAccessToken(any(Long.class), anyString(), any())).thenReturn("jwt");
    }

    private User user(long id, String username, String hash) {
        User u = new User();
        u.setId(id);
        u.setUsername(username);
        u.setEmail(username + "@example.com");
        u.setPasswordHash(hash);
        u.getRoles().add(new Role(Role.USER));
        return u;
    }

    @Test
    void register_hashesPassword_andNeverStoresPlaintext() {
        when(userRepository.existsByUsernameIgnoreCase("newbie")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("n@example.com")).thenReturn(false);
        when(roleRepository.findByName(Role.USER)).thenReturn(Optional.of(new Role(Role.USER)));
        when(passwordEncoder.encode("SuperSecret123")).thenReturn("$2a$12$hash");
        when(userRepository.save(any())).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(7L);
            return u;
        });

        var result = authService.register(new RegisterRequest("newbie", "n@example.com", "SuperSecret123"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("$2a$12$hash");
        assertThat(captor.getValue().getPasswordHash()).doesNotContain("SuperSecret123");
        assertThat(result.accessToken()).isEqualTo("jwt");
        assertThat(result.rawRefreshToken()).isEqualTo("raw-refresh");
    }

    @Test
    void register_rejectsDuplicateUsername() {
        when(userRepository.existsByUsernameIgnoreCase("taken")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("taken", "t@example.com", "SuperSecret123")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void login_failsGenerically_forUnknownUser() {
        when(userRepository.findByUsernameIgnoreCase("ghost")).thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("ghost", "pw")))
                .isInstanceOf(AuthenticationFailedException.class)
                .hasMessage("Invalid credentials."); // no user-enumeration hints
        // Timing equalization: a bcrypt compare still happened.
        verify(passwordEncoder).matches(eq("pw"), anyString());
    }

    @Test
    void login_recordsFailedAttempt_inItsOwnTransaction() {
        User u = user(1L, "victim", "$2a$12$hash");
        when(userRepository.findByUsernameIgnoreCase("victim")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("wrong", "$2a$12$hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("victim", "wrong")))
                .isInstanceOf(AuthenticationFailedException.class);
        // Delegated to a REQUIRES_NEW service so the counter survives the
        // rollback caused by the thrown exception.
        verify(loginProtection).recordFailedAttempt(1L);
    }

    @Test
    void login_rejectsLockedAccount_evenWithCorrectPassword() {
        User u = user(1L, "victim", "$2a$12$hash");
        u.setLockedUntil(Instant.now().plusSeconds(600));
        when(userRepository.findByUsernameIgnoreCase("victim")).thenReturn(Optional.of(u));

        assertThatThrownBy(() -> authService.login(new LoginRequest("victim", "right")))
                .isInstanceOf(AccountLockedException.class);
    }

    @Test
    void login_resetsFailureCounter_onSuccess() {
        User u = user(1L, "victim", "$2a$12$hash");
        u.setFailedLoginAttempts(3);
        when(userRepository.findByUsernameIgnoreCase("victim")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("right", "$2a$12$hash")).thenReturn(true);
        when(refreshTokenRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        authService.login(new LoginRequest("victim", "right"));

        assertThat(u.getFailedLoginAttempts()).isZero();
        assertThat(u.getLockedUntil()).isNull();
    }

    @Test
    void refresh_rotatesToken_andRevokesTheOldOne() {
        User u = user(1L, "alice", "$2a$12$hash");
        RefreshToken current = new RefreshToken();
        current.setId(100L);
        current.setUser(u);
        current.setTokenHash("hash:old-token");
        current.setExpiresAt(Instant.now().plusSeconds(3600));

        RefreshToken replacement = new RefreshToken();
        replacement.setId(101L);
        replacement.setUser(u);
        replacement.setTokenHash("hash:raw-refresh");
        replacement.setExpiresAt(Instant.now().plusSeconds(3600));

        when(refreshTokenRepository.findByTokenHash("hash:old-token")).thenReturn(Optional.of(current));
        when(refreshTokenRepository.findByTokenHash("hash:raw-refresh")).thenReturn(Optional.of(replacement));
        when(refreshTokenRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = authService.refresh("old-token");

        assertThat(result.rawRefreshToken()).isEqualTo("raw-refresh");
        assertThat(current.getRevokedAt()).isNotNull();
        assertThat(current.getReplacedById()).isEqualTo(101L);
    }

    @Test
    void refresh_detectsReuse_andRevokesAllSessionsForTheUser() {
        User u = user(1L, "alice", "$2a$12$hash");
        RefreshToken stolen = new RefreshToken();
        stolen.setId(100L);
        stolen.setUser(u);
        stolen.setTokenHash("hash:stolen");
        stolen.setExpiresAt(Instant.now().plusSeconds(3600));
        stolen.setRevokedAt(Instant.now().minusSeconds(60)); // already rotated
        stolen.setReplacedById(101L);

        when(refreshTokenRepository.findByTokenHash("hash:stolen")).thenReturn(Optional.of(stolen));

        assertThatThrownBy(() -> authService.refresh("stolen"))
                .isInstanceOf(InvalidRefreshTokenException.class);
        verify(loginProtection).revokeAllSessions(1L);
    }

    @Test
    void refresh_rejectsUnknownToken() {
        when(refreshTokenRepository.findByTokenHash("hash:junk")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.refresh("junk"))
                .isInstanceOf(InvalidRefreshTokenException.class);
    }
}
