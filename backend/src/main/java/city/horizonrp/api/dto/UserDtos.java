package city.horizonrp.api.dto;

import city.horizonrp.api.domain.Role;
import city.horizonrp.api.domain.User;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

/**
 * Role-scoped user projections (BOPLA / excessive-data-exposure prevention).
 * The JPA entity is never serialized directly; each consumer gets exactly the
 * fields its role is entitled to:
 *
 * <ul>
 *   <li>{@link UserPublicDto} — what any user may see about another user.</li>
 *   <li>{@link UserSelfDto}   — what a user may see about themselves.</li>
 *   <li>{@link UserAdminDto}  — staff/admin management view.</li>
 * </ul>
 */
public final class UserDtos {

    private UserDtos() {}

    public record UserPublicDto(Long id, String username) {

        public static UserPublicDto from(User u) {
            return new UserPublicDto(u.getId(), u.getUsername());
        }
    }

    public record UserSelfDto(
            Long id,
            String username,
            String email,
            String fivemId,
            String discordId,
            List<String> roles,
            Instant createdAt
    ) {
        public static UserSelfDto from(User u) {
            return new UserSelfDto(
                    u.getId(), u.getUsername(), u.getEmail(), u.getFivemId(), u.getDiscordId(),
                    u.getRoles().stream().map(Role::getName).sorted().toList(),
                    u.getCreatedAt());
        }
    }

    public record UserAdminDto(
            Long id,
            String username,
            String email,
            List<String> roles,
            boolean enabled,
            int failedLoginAttempts,
            Instant lockedUntil,
            Instant createdAt
    ) {
        public static UserAdminDto from(User u) {
            return new UserAdminDto(
                    u.getId(), u.getUsername(), u.getEmail(),
                    u.getRoles().stream().map(Role::getName).sorted().toList(),
                    u.isEnabled(), u.getFailedLoginAttempts(), u.getLockedUntil(),
                    u.getCreatedAt());
        }
    }

    /**
     * Profile self-update: deliberately only linked-game-account fields.
     * role / enabled / email / id are NOT bindable here — mass assignment
     * protection by construction.
     */
    public record UpdateProfileRequest(
            @Size(max = 64) @Pattern(regexp = "^[A-Za-z0-9:_-]*$") String fivemId,
            @Size(max = 64) @Pattern(regexp = "^[A-Za-z0-9#._-]*$") String discordId
    ) {}
}
