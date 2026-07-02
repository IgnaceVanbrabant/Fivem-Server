package com.fivemserver.rpdemo.dto.user;

import jakarta.validation.constraints.Size;

/**
 * Profile update payload. Deliberately excludes username, email, password,
 * role, id, enabled and balance — a user can NEVER escalate privileges or
 * mutate protected fields through this endpoint (mass-assignment protection).
 */
public record UpdateProfileRequest(
        @Size(max = 64) String displayName,
        @Size(max = 64) String discordId,
        @Size(max = 64) String fivemId
) {
}
