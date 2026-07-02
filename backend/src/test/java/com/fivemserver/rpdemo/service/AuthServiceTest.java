package com.fivemserver.rpdemo.service;

import com.fivemserver.rpdemo.config.AppProperties;
import com.fivemserver.rpdemo.domain.Role;
import com.fivemserver.rpdemo.domain.RoleName;
import com.fivemserver.rpdemo.domain.User;
import com.fivemserver.rpdemo.dto.auth.LoginRequest;
import com.fivemserver.rpdemo.dto.auth.RegisterRequest;
import com.fivemserver.rpdemo.exception.ConflictException;
import com.fivemserver.rpdemo.exception.UnauthorizedException;
import com.fivemserver.rpdemo.repository.RoleRepository;
import com.fivemserver.rpdemo.repository.UserRepository;
import com.fivemserver.rpdemo.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private org.springframework.security.crypto.password.PasswordEncoder encoder;
    private AuthService authService;
    private AppProperties props;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        roleRepository = mock(RoleRepository.class);
        encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(4); // low cost = fast tests
        props = new AppProperties();
        props.getJwt().setSecret("test-secret-key-that-is-definitely-32-bytes-long!!");
        JwtService jwtService = new JwtService(props);
        RefreshTokenService refreshTokenService = mock(RefreshTokenService.class);
        when(refreshTokenService.issue(any())).thenAnswer(inv ->
                new RefreshTokenService.IssuedToken("raw-token", new com.fivemserver.rpdemo.domain.RefreshToken()));
        when(refreshTokenService.getRefreshTtlSeconds()).thenReturn(3600L);

        authService = new AuthService(userRepository, roleRepository, encoder, jwtService, refreshTokenService, props);
    }

    @Test
    void register_rejectsDuplicateUsername() {
        when(userRepository.existsByUsernameIgnoreCase("taken")).thenReturn(true);
        RegisterRequest req = new RegisterRequest("taken", "a@b.com", "password12", "Name");

        assertThatThrownBy(() -> authService.register(req)).isInstanceOf(ConflictException.class);
    }

    @Test
    void login_locksAccountAfterMaxFailedAttempts() {
        User user = userWithPassword("correct-horse");
        // Start just below the threshold so the next failure triggers lockout.
        user.setFailedLoginAttempts(props.getSecurity().getMaxFailedLogins() - 1);
        when(userRepository.findByUsername("player")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(new LoginRequest("player", "wrong")))
                .isInstanceOf(UnauthorizedException.class);

        assertThat(user.getFailedLoginAttempts()).isEqualTo(props.getSecurity().getMaxFailedLogins());
        assertThat(user.getLockoutUntil()).isNotNull();
    }

    @Test
    void login_succeedsAndResetsCounters() {
        User user = userWithPassword("correct-horse");
        user.setFailedLoginAttempts(2);
        when(userRepository.findByUsername("player")).thenReturn(Optional.of(user));

        var result = authService.login(new LoginRequest("player", "correct-horse"));

        assertThat(result.response().accessToken()).isNotBlank();
        assertThat(user.getFailedLoginAttempts()).isZero();
        assertThat(user.getLockoutUntil()).isNull();
    }

    @Test
    void login_unknownUser_isUnauthorized_withoutRevealingExistence() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("ghost", "whatever")))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid credentials");
    }

    private User userWithPassword(String rawPassword) {
        User user = new User();
        user.setUsername("player");
        user.setEmail("player@example.com");
        user.setPasswordHash(encoder.encode(rawPassword));
        user.setEnabled(true);
        Role role = new Role(RoleName.ROLE_USER);
        user.getRoles().add(role);
        return user;
    }
}
