package com.redwoodrp.api.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        String issuer,
        String signingKey,
        long accessTokenMinutes,
        long refreshTokenDays) {
}
