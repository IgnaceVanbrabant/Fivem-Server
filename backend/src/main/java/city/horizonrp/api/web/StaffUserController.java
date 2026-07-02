package city.horizonrp.api.web;

import city.horizonrp.api.dto.UserDtos.UserAdminDto;
import city.horizonrp.api.security.AuthenticatedUser;
import city.horizonrp.api.service.AuditService;
import city.horizonrp.api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff/users")
@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
@Tag(name = "Staff — Users", description = "User management view (STAFF/ADMIN only)")
public class StaffUserController {

    private final UserService userService;
    private final AuditService auditService;

    public StaffUserController(UserService userService, AuditService auditService) {
        this.userService = userService;
        this.auditService = auditService;
    }

    @GetMapping
    @Operation(summary = "All users (admin projection — no password hashes ever leave the API)")
    public List<UserAdminDto> users(@AuthenticationPrincipal AuthenticatedUser actor) {
        auditService.record(actor, "USER_LIST_VIEWED", "USER", null, null);
        return userService.listAll().stream().map(UserAdminDto::from).toList();
    }
}
