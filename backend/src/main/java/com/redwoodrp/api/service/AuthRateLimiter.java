package com.redwoodrp.api.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class AuthRateLimiter {
    private static final int LIMIT = 8;
    private static final Duration WINDOW = Duration.ofMinutes(5);
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public void check(String key) {
        Bucket bucket = buckets.compute(key, (ignored, current) -> {
            Instant now = Instant.now();
            if (current == null || now.isAfter(current.resetAt)) {
                return new Bucket(1, now.plus(WINDOW));
            }
            return new Bucket(current.count + 1, current.resetAt);
        });
        if (bucket.count > LIMIT) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many authentication attempts");
        }
    }

    private record Bucket(int count, Instant resetAt) {
    }
}
