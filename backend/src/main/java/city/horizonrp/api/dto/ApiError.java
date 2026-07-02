package city.horizonrp.api.dto;

import java.time.Instant;
import java.util.Map;

/**
 * The only error shape ever returned to clients. Messages are generic by
 * design — no stack traces, no SQL state, no internal class names.
 */
public record ApiError(int status, String error, String message, Instant timestamp, Map<String, String> fieldErrors) {

    public static ApiError of(int status, String error, String message) {
        return new ApiError(status, error, message, Instant.now(), null);
    }

    public static ApiError validation(String message, Map<String, String> fieldErrors) {
        return new ApiError(400, "Bad Request", message, Instant.now(), fieldErrors);
    }
}
