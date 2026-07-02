package com.fivemserver.rpdemo.security;

import java.security.Principal;

/**
 * Lightweight authenticated principal derived from the JWT. Carries the
 * trusted, server-verified user id used for all object-level authorization.
 */
public record AuthenticatedUser(Long id, String username) implements Principal {

    @Override
    public String getName() {
        return username;
    }
}
