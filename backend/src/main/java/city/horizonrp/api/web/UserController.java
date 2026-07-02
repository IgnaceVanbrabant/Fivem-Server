package city.horizonrp.api.web;

import city.horizonrp.api.dto.UserDtos.UpdateProfileRequest;
import city.horizonrp.api.dto.UserDtos.UserSelfDto;
import city.horizonrp.api.security.AuthenticatedUser;
import city.horizonrp.api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * There is deliberately no GET /api/users/{id} for regular users: profile
 * data is only exposed as "me" (self view). Staff user management lives
 * under /api/staff/users with its own role gate.
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Self profile")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "The authenticated user's own profile")
    public UserSelfDto me(@AuthenticationPrincipal AuthenticatedUser actor) {
        return UserSelfDto.from(userService.getById(actor.id()));
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update linked FiveM/Discord IDs (only those fields are bindable)")
    public UserSelfDto updateMe(@AuthenticationPrincipal AuthenticatedUser actor,
                                @Valid @RequestBody UpdateProfileRequest request) {
        return UserSelfDto.from(userService.updateOwnProfile(actor.id(), request));
    }
}
