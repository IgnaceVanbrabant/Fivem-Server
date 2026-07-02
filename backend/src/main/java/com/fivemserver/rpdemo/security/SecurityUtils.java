package com.fivemserver.rpdemo.security;

import com.fivemserver.rpdemo.domain.RoleName;
import com.fivemserver.rpdemo.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

/** Helpers for reading the trusted authenticated principal from the context. */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static AuthenticatedUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new UnauthorizedException("Authentication required");
        }
        return user;
    }

    public static Long currentUserId() {
        return currentUser().id();
    }

    public static boolean hasRole(RoleName role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        for (GrantedAuthority authority : auth.getAuthorities()) {
            if (authority.getAuthority().equals(role.name())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isStaffOrAdmin() {
        return hasRole(RoleName.ROLE_STAFF) || hasRole(RoleName.ROLE_ADMIN);
    }
}
