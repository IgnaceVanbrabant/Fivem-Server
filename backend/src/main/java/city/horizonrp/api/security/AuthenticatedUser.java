package city.horizonrp.api.security;

import city.horizonrp.api.domain.Role;
import java.util.List;

/**
 * The authenticated principal extracted from a validated access token.
 * Carries only what authorization checks need — never the entity itself.
 */
public record AuthenticatedUser(long id, String username, List<String> roles) {

    public boolean isStaff() {
        return roles.contains(Role.STAFF) || roles.contains(Role.ADMIN);
    }

    public boolean isAdmin() {
        return roles.contains(Role.ADMIN);
    }
}
