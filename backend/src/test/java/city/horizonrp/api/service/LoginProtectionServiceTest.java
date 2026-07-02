package city.horizonrp.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import city.horizonrp.api.config.SecurityProperties;
import city.horizonrp.api.domain.User;
import city.horizonrp.api.repository.RefreshTokenRepository;
import city.horizonrp.api.repository.UserRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LoginProtectionServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;

    private LoginProtectionService service;
    private User user;

    @BeforeEach
    void setUp() {
        SecurityProperties props = new SecurityProperties(
                new SecurityProperties.Jwt("c2VjcmV0", Duration.ofMinutes(15), Duration.ofDays(14), "test"),
                "http://localhost:3000", false,
                new SecurityProperties.Login(5, Duration.ofMinutes(15)));
        service = new LoginProtectionService(userRepository, refreshTokenRepository, props);
        user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    }

    @Test
    void countsAttempts_withoutLocking_belowThreshold() {
        user.setFailedLoginAttempts(2);

        service.recordFailedAttempt(1L);

        assertThat(user.getFailedLoginAttempts()).isEqualTo(3);
        assertThat(user.getLockedUntil()).isNull();
    }

    @Test
    void locksAccount_onceThresholdIsReached() {
        user.setFailedLoginAttempts(4); // next failure is the 5th

        service.recordFailedAttempt(1L);

        assertThat(user.getLockedUntil()).isAfter(Instant.now());
        assertThat(user.getFailedLoginAttempts()).isZero(); // reset for after the lock expires
    }
}
