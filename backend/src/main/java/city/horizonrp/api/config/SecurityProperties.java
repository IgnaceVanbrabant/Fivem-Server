package city.horizonrp.api.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(
        Jwt jwt,
        String corsAllowedOrigin,
        boolean secureCookies,
        Login login
) {
    public record Jwt(String secret, Duration accessTokenTtl, Duration refreshTokenTtl, String issuer) {}

    public record Login(int maxFailedAttempts, Duration lockoutDuration) {}
}
