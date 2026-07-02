package city.horizonrp.api.service;

import city.horizonrp.api.domain.User;
import city.horizonrp.api.dto.UserDtos.UpdateProfileRequest;
import city.horizonrp.api.repository.UserRepository;
import city.horizonrp.api.service.exception.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public User getById(long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found."));
    }

    /**
     * Self-service profile update. The request DTO only exposes fivemId and
     * discordId — role, email, enabled, balance-style fields simply cannot be
     * bound from the outside (mass assignment protection).
     */
    @Transactional
    public User updateOwnProfile(long userId, UpdateProfileRequest request) {
        User user = getById(userId);
        user.setFivemId(emptyToNull(request.fivemId()));
        user.setDiscordId(emptyToNull(request.discordId()));
        return user;
    }

    @Transactional(readOnly = true)
    public List<User> listAll() {
        return userRepository.findAll();
    }

    private String emptyToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
