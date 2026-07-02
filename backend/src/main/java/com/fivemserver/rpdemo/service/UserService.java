package com.fivemserver.rpdemo.service;

import com.fivemserver.rpdemo.domain.User;
import com.fivemserver.rpdemo.dto.user.UpdateProfileRequest;
import com.fivemserver.rpdemo.dto.user.UserSelfDTO;
import com.fivemserver.rpdemo.exception.NotFoundException;
import com.fivemserver.rpdemo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserSelfDTO getSelf(Long userId) {
        return UserSelfDTO.from(load(userId));
    }

    /**
     * Updates only the whitelisted, non-privileged profile fields. There is no
     * code path here that can set role, enabled, id, email/username or any
     * balance — protecting against mass assignment / privilege escalation.
     */
    @Transactional
    public UserSelfDTO updateProfile(Long userId, UpdateProfileRequest request) {
        User user = load(userId);
        if (request.displayName() != null) {
            user.setDisplayName(request.displayName().isBlank() ? null : request.displayName().trim());
        }
        if (request.discordId() != null) {
            user.setDiscordId(request.discordId().isBlank() ? null : request.discordId().trim());
        }
        if (request.fivemId() != null) {
            user.setFivemId(request.fivemId().isBlank() ? null : request.fivemId().trim());
        }
        return UserSelfDTO.from(user);
    }

    private User load(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
