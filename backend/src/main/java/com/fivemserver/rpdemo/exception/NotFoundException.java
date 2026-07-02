package com.fivemserver.rpdemo.exception;

/**
 * Thrown when a resource does not exist OR when the caller is not permitted to
 * see it. We deliberately return 404 (not 403) for object-level ownership
 * failures so the API does not leak the existence of other users' resources.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
