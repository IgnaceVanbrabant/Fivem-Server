package city.horizonrp.api.service;

import city.horizonrp.api.config.SecurityProperties;
import city.horizonrp.api.repository.RefreshTokenRepository;
import city.horizonrp.api.repository.UserRepository;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Security side effects that MUST survive the surrounding transaction being
 * rolled back by a thrown auth exception. Both methods run in REQUIRES_NEW
 * transactions: without this, "increment failed logins" and "revoke all
 * sessions on token reuse" would be silently undone by the rollback of the
 * failing login/refresh transaction.
 */
@Service
public class LoginProtectionService {

    private static final Logger log = LoggerFactory.getLogger(LoginProtectionService.class);

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final SecurityProperties props;

    public LoginProtectionService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository,
                                  SecurityProperties props) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.props = props;
    }

    /** Counts a failed login and locks the account once the threshold is hit. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailedAttempt(long userId) {
        userRepository.findById(userId).ifPresent(user -> {
            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);
            if (attempts >= props.login().maxFailedAttempts()) {
                user.setLockedUntil(Instant.now().plus(props.login().lockoutDuration()));
                user.setFailedLoginAttempts(0);
                log.warn("Account locked after repeated failed logins: userId={}", userId);
            }
        });
    }

    /** Kills every active session for a user (refresh-token theft response). */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void revokeAllSessions(long userId) {
        int revoked = refreshTokenRepository.revokeAllForUser(userId, Instant.now());
        log.warn("Revoked {} refresh token(s) for user id={} after token reuse detection", revoked, userId);
    }
}
