package com.fivemserver.rpdemo.dto.user;

import com.fivemserver.rpdemo.domain.Role;
import com.fivemserver.rpdemo.domain.User;

import java.util.List;

/** Projection returned to the user about their own account. */
public record UserSelfDTO(
        Long id,
        String username,
        String email,
        String displayName,
        String discordId,
        String fivemId,
        List<String> roles
) {
    public static UserSelfDTO from(User user) {
        return new UserSelfDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getDiscordId(),
                user.getFivemId(),
                user.getRoles().stream().map(Role::getName).map(Enum::name).sorted().toList()
        );
    }
}
