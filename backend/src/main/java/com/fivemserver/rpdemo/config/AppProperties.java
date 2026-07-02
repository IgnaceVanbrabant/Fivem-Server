package com.fivemserver.rpdemo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Strongly-typed application configuration. All sensitive values (JWT secret,
 * DB creds) come from environment variables — see application.yml and
 * .env.example. Nothing secret is hard-coded.
 */
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Jwt jwt = new Jwt();
    private final Cors cors = new Cors();
    private final Security security = new Security();
    private final Tebex tebex = new Tebex();

    public Jwt getJwt() {
        return jwt;
    }

    public Cors getCors() {
        return cors;
    }

    public Security getSecurity() {
        return security;
    }

    public Tebex getTebex() {
        return tebex;
    }

    public static class Jwt {
        /** HMAC signing secret (>= 32 bytes). Injected from JWT_SECRET env var. */
        private String secret = "";
        private String issuer = "fivem-rp-demo";
        /** Access token lifetime in seconds (default 15 minutes). */
        private long accessTokenTtlSeconds = 900;
        /** Refresh token lifetime in seconds (default 30 days). */
        private long refreshTokenTtlSeconds = 2_592_000;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public String getIssuer() {
            return issuer;
        }

        public void setIssuer(String issuer) {
            this.issuer = issuer;
        }

        public long getAccessTokenTtlSeconds() {
            return accessTokenTtlSeconds;
        }

        public void setAccessTokenTtlSeconds(long accessTokenTtlSeconds) {
            this.accessTokenTtlSeconds = accessTokenTtlSeconds;
        }

        public long getRefreshTokenTtlSeconds() {
            return refreshTokenTtlSeconds;
        }

        public void setRefreshTokenTtlSeconds(long refreshTokenTtlSeconds) {
            this.refreshTokenTtlSeconds = refreshTokenTtlSeconds;
        }
    }

    public static class Cors {
        /** Exact allowed frontend origins. No wildcards in production. */
        private List<String> allowedOrigins = List.of("http://localhost:3000");

        public List<String> getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(List<String> allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }

    public static class Security {
        /** BCrypt cost factor. Requirement: >= 12. */
        private int bcryptStrength = 12;
        /** Failed logins before the account is temporarily locked. */
        private int maxFailedLogins = 5;
        /** Base lockout window (seconds); grows with repeated lockouts. */
        private long lockoutSeconds = 900;
        /** Name of the refresh-token cookie. */
        private String refreshCookieName = "rp_refresh";
        /** Whether the refresh cookie is marked Secure (disable only for local http). */
        private boolean cookieSecure = true;
        /** Whether to seed demo accounts + catalogue on startup. */
        private boolean seedDemoData = true;

        public int getBcryptStrength() {
            return bcryptStrength;
        }

        public void setBcryptStrength(int bcryptStrength) {
            this.bcryptStrength = bcryptStrength;
        }

        public int getMaxFailedLogins() {
            return maxFailedLogins;
        }

        public void setMaxFailedLogins(int maxFailedLogins) {
            this.maxFailedLogins = maxFailedLogins;
        }

        public long getLockoutSeconds() {
            return lockoutSeconds;
        }

        public void setLockoutSeconds(long lockoutSeconds) {
            this.lockoutSeconds = lockoutSeconds;
        }

        public String getRefreshCookieName() {
            return refreshCookieName;
        }

        public void setRefreshCookieName(String refreshCookieName) {
            this.refreshCookieName = refreshCookieName;
        }

        public boolean isCookieSecure() {
            return cookieSecure;
        }

        public void setCookieSecure(boolean cookieSecure) {
            this.cookieSecure = cookieSecure;
        }

        public boolean isSeedDemoData() {
            return seedDemoData;
        }

        public void setSeedDemoData(boolean seedDemoData) {
            this.seedDemoData = seedDemoData;
        }
    }

    public static class Tebex {
        /** Webhook signing secret (stubbed verification). From env var. */
        private String webhookSecret = "";

        public String getWebhookSecret() {
            return webhookSecret;
        }

        public void setWebhookSecret(String webhookSecret) {
            this.webhookSecret = webhookSecret;
        }
    }
}
