package com.fivemserver.rpdemo.security;

import com.fivemserver.rpdemo.config.AppProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

/**
 * CSRF protection for cookie-based, state-changing endpoints (token refresh /
 * logout). The API itself is stateless and uses Bearer tokens, so it is not
 * CSRF-able; but the refresh token lives in an httpOnly cookie the browser
 * attaches automatically, so those endpoints need a defence.
 *
 * <p>Uses the double-submit-cookie pattern: a non-httpOnly {@code rp_csrf}
 * cookie is issued, and protected requests must echo its value in the
 * {@code X-CSRF-Token} header. Combined with {@code SameSite=Strict} on the
 * cookies this blocks cross-site forgery.
 */
@Component
public class CsrfDoubleSubmitFilter extends OncePerRequestFilter {

    public static final String CSRF_COOKIE = "rp_csrf";
    public static final String CSRF_HEADER = "X-CSRF-Token";

    private static final Set<String> PROTECTED_PATHS = Set.of(
            "/api/auth/refresh",
            "/api/auth/logout"
    );

    private final SecureRandom random = new SecureRandom();
    private final AppProperties props;

    public CsrfDoubleSubmitFilter(AppProperties props) {
        this.props = props;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String existing = readCookie(request, CSRF_COOKIE);
        if (existing == null) {
            existing = issueToken(response);
        }

        boolean stateChanging = !"GET".equalsIgnoreCase(request.getMethod())
                && !"HEAD".equalsIgnoreCase(request.getMethod())
                && !"OPTIONS".equalsIgnoreCase(request.getMethod());

        if (stateChanging && PROTECTED_PATHS.contains(request.getServletPath())) {
            String header = request.getHeader(CSRF_HEADER);
            if (header == null || !constantTimeEquals(header, existing)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token mismatch");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private String issueToken(HttpServletResponse response) {
        byte[] buf = new byte[32];
        random.nextBytes(buf);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(buf);
        // Not httpOnly on purpose: the SPA must read it to echo it in a header.
        // Persisted (Max-Age) so it survives browser restarts alongside the
        // long-lived refresh cookie, otherwise a returning user's first
        // /auth/refresh would fail the double-submit check.
        StringBuilder cookie = new StringBuilder();
        cookie.append(CSRF_COOKIE).append('=').append(token)
                .append("; Path=/; SameSite=Strict")
                .append("; Max-Age=").append(props.getJwt().getRefreshTokenTtlSeconds());
        if (props.getSecurity().isCookieSecure()) {
            cookie.append("; Secure");
        }
        response.addHeader("Set-Cookie", cookie.toString());
        return token;
    }

    private static String readCookie(HttpServletRequest request, String name) {
        if (request.getCookies() == null) {
            return null;
        }
        for (Cookie c : request.getCookies()) {
            if (c.getName().equals(name)) {
                return c.getValue();
            }
        }
        return null;
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
