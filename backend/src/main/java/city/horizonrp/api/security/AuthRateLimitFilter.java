package city.horizonrp.api.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Per-client-IP rate limiting for credential endpoints (brute-force
 * mitigation): 10 requests/min for login, 5/min for register. In-memory
 * buckets are fine for a single-node demo; a real deployment would back
 * Bucket4j with Redis.
 */
@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_TRACKED_IPS = 10_000;

    private final Map<String, Bucket> loginBuckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> registerBuckets = new ConcurrentHashMap<>();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !("POST".equals(request.getMethod())
                && (path.equals("/api/auth/login") || path.equals("/api/auth/register")));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        boolean isLogin = request.getRequestURI().equals("/api/auth/login");
        Map<String, Bucket> buckets = isLogin ? loginBuckets : registerBuckets;
        if (buckets.size() > MAX_TRACKED_IPS) {
            buckets.clear();
        }
        Bucket bucket = buckets.computeIfAbsent(clientIp(request), ip -> newBucket(isLogin));
        if (bucket.tryConsume(1)) {
            chain.doFilter(request, response);
        } else {
            response.setStatus(429);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"status\":429,\"error\":\"Too Many Requests\","
                    + "\"message\":\"Too many attempts. Please try again later.\"}");
        }
    }

    private Bucket newBucket(boolean isLogin) {
        Bandwidth limit = isLogin
                ? Bandwidth.builder().capacity(10).refillGreedy(10, Duration.ofMinutes(1)).build()
                : Bandwidth.builder().capacity(5).refillGreedy(5, Duration.ofMinutes(1)).build();
        return Bucket.builder().addLimit(limit).build();
    }

    private String clientIp(HttpServletRequest request) {
        // Behind a trusted reverse proxy, configure server.forward-headers-strategy
        // and use getRemoteAddr(); do not blindly trust X-Forwarded-For.
        return request.getRemoteAddr();
    }
}
