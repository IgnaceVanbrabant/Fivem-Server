package com.fivemserver.rpdemo.web;

import com.fivemserver.rpdemo.dto.user.UpdateProfileRequest;
import com.fivemserver.rpdemo.dto.user.UserSelfDTO;
import com.fivemserver.rpdemo.security.AuthenticatedUser;
import com.fivemserver.rpdemo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Get my profile")
    @GetMapping("/me")
    public UserSelfDTO getMe(@AuthenticationPrincipal AuthenticatedUser principal) {
        // Always keyed on the server-verified principal id — never a path param.
        return userService.getSelf(principal.id());
    }

    @Operation(summary = "Update my (non-privileged) profile fields")
    @PutMapping("/me")
    public UserSelfDTO updateMe(@AuthenticationPrincipal AuthenticatedUser principal,
                                @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(principal.id(), request);
    }
}
