package com.fivemserver.rpdemo.web;

import com.fivemserver.rpdemo.domain.TicketStatus;
import com.fivemserver.rpdemo.dto.ticket.CreateMessageRequest;
import com.fivemserver.rpdemo.dto.ticket.TicketDetailDTO;
import com.fivemserver.rpdemo.dto.ticket.TicketSummaryDTO;
import com.fivemserver.rpdemo.dto.ticket.UpdateTicketStatusRequest;
import com.fivemserver.rpdemo.security.AuthenticatedUser;
import com.fivemserver.rpdemo.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Staff-only ticket management. Lives under a separate {@code /api/staff/**}
 * path (URL-gated by the security config) AND every method carries an explicit
 * {@code @PreAuthorize} check (method-level security) — defense in depth.
 */
@RestController
@RequestMapping("/api/staff/tickets")
@PreAuthorize("hasAnyRole('STAFF','ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Support Tickets (staff)")
public class StaffTicketController {

    private final TicketService ticketService;

    public StaffTicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @Operation(summary = "List all tickets across users, optionally filtered by status")
    @GetMapping
    public List<TicketSummaryDTO> all(@RequestParam(name = "status", required = false) TicketStatus status) {
        return ticketService.listAllTickets(status);
    }

    @Operation(summary = "View any ticket thread (audit-logged)")
    @GetMapping("/{id}")
    public TicketDetailDTO get(@AuthenticationPrincipal AuthenticatedUser principal,
                               @PathVariable Long id) {
        return ticketService.getTicketAsStaff(principal.id(), id);
    }

    @Operation(summary = "Reply to any ticket as staff (audit-logged)")
    @PostMapping("/{id}/messages")
    public TicketDetailDTO reply(@AuthenticationPrincipal AuthenticatedUser principal,
                                 @PathVariable Long id,
                                 @Valid @RequestBody CreateMessageRequest request) {
        return ticketService.replyAsStaff(principal.id(), id, request);
    }

    @Operation(summary = "Change a ticket's status (audit-logged)")
    @PatchMapping("/{id}/status")
    public TicketDetailDTO updateStatus(@AuthenticationPrincipal AuthenticatedUser principal,
                                        @PathVariable Long id,
                                        @Valid @RequestBody UpdateTicketStatusRequest request) {
        return ticketService.updateStatusAsStaff(principal.id(), id, request.status());
    }
}
