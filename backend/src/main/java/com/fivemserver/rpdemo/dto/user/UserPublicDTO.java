package com.fivemserver.rpdemo.dto.user;

import com.fivemserver.rpdemo.domain.User;

/** Minimal public projection — safe to expose to any authenticated caller. */
public record UserPublicDTO(Long id, String displayName) {
    public static UserPublicDTO from(User user) {
        String name = user.getDisplayName() != null ? user.getDisplayName() : user.getUsername();
        return new UserPublicDTO(user.getId(), name);
    }
}
