package city.horizonrp.api.service.exception;

public class InvalidRefreshTokenException extends RuntimeException {

    public InvalidRefreshTokenException() {
        super("Session expired. Please sign in again.");
    }
}
