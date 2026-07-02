package city.horizonrp.api.service.exception;

/**
 * Also thrown when a resource exists but belongs to another user: returning
 * 404 instead of 403 avoids confirming the existence of other users' data
 * (resource-id enumeration hardening).
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
