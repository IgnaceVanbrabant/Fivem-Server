package com.fivemserver.rpdemo.dto.user;

import com.fivemserver.rpdemo.domain.Role;
import com.fivemserver.rpdemo.domain.User;

import java.time.Instant;
import java.util.List;

/** Fuller projection for admin user-management views. */
public record UserAdminDTO(
        Long id,
        String username,
        String email,
        String displayName,
        String discordId,
        String fivemId,
        boolean enabled,
        int failedLoginAttempts,
        Instant lockoutUntil,
        List<String> roles,
        Instant createdAt
) {
    public static UserAdminDTO from(User user) {
        return new UserAdminDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getDiscordId(),
                user.getFivemId(),
                user.isEnabled(),
                user.getFailedLoginAttempts(),
                user.getLockoutUntil(),
                user.getRoles().stream().map(Role::getName).map(Enum::name).sorted().toList(),
                user.getCreatedAt()
        );
    }
}
