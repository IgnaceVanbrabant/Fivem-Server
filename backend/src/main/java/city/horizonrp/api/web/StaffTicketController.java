package city.horizonrp.api.web;

import city.horizonrp.api.domain.SupportTicket;
import city.horizonrp.api.dto.TicketDtos.CreateMessageRequest;
import city.horizonrp.api.dto.TicketDtos.MessageDto;
import city.horizonrp.api.dto.TicketDtos.TicketDetailDto;
import city.horizonrp.api.dto.TicketDtos.TicketSummaryDto;
import city.horizonrp.api.security.AuthenticatedUser;
import city.horizonrp.api.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import city.horizonrp.api.dto.TicketDtos.UpdateTicketStatusRequest;

/**
 * Staff-only ticket operations. Three independent layers enforce the role:
 * the /api/staff/** route rule in SecurityConfig, @PreAuthorize on every
 * method here, and a requireStaff() re-check inside TicketService.
 * All accesses are written to the audit log.
 */
@RestController
@RequestMapping("/api/staff/tickets")
@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
@Tag(name = "Staff — Tickets", description = "Cross-user ticket management (STAFF/ADMIN only, audited)")
public class StaffTicketController {

    private final TicketService ticketService;

    public StaffTicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    @Operation(summary = "All tickets across all users, optionally filtered by status")
    public List<TicketSummaryDto> tickets(@AuthenticationPrincipal AuthenticatedUser actor,
                                          @RequestParam(required = false) SupportTicket.Status status) {
        return ticketService.listAllAsStaff(actor, status).stream().map(TicketSummaryDto::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Any ticket with its full thread (view is audit-logged)")
    public TicketDetailDto ticket(@AuthenticationPrincipal AuthenticatedUser actor, @PathVariable long id) {
        var ticket = ticketService.getAsStaff(actor, id);
        return TicketDetailDto.from(ticket, ticketService.getMessages(id));
    }

    @PostMapping("/{id}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Reply to a ticket as staff (audit-logged)")
    public MessageDto reply(@AuthenticationPrincipal AuthenticatedUser actor,
                            @PathVariable long id,
                            @Valid @RequestBody CreateMessageRequest request) {
        return MessageDto.from(ticketService.replyAsStaff(actor, id, request.body()));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Change ticket status (audit-logged)")
    public TicketDetailDto updateStatus(@AuthenticationPrincipal AuthenticatedUser actor,
                                        @PathVariable long id,
                                        @Valid @RequestBody UpdateTicketStatusRequest request) {
        var ticket = ticketService.updateStatusAsStaff(actor, id, request.status());
        return TicketDetailDto.from(ticket, ticketService.getMessages(id));
    }
}
