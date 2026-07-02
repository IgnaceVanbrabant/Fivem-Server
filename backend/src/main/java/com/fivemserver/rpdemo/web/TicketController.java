package com.fivemserver.rpdemo.web;

import com.fivemserver.rpdemo.dto.ticket.CreateMessageRequest;
import com.fivemserver.rpdemo.dto.ticket.CreateTicketRequest;
import com.fivemserver.rpdemo.dto.ticket.TicketDetailDTO;
import com.fivemserver.rpdemo.dto.ticket.TicketSummaryDTO;
import com.fivemserver.rpdemo.security.AuthenticatedUser;
import com.fivemserver.rpdemo.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * User-facing support tickets. Every operation is scoped to the authenticated
 * user's own tickets — there is no way through this controller to read or
 * write another user's ticket.
 */
@RestController
@RequestMapping("/api/tickets")
@Tag(name = "Support Tickets (user)")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @Operation(summary = "Open a new support ticket")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketDetailDTO create(@AuthenticationPrincipal AuthenticatedUser principal,
                                  @Valid @RequestBody CreateTicketRequest request) {
        return ticketService.createTicket(principal.id(), request);
    }

    @Operation(summary = "List my tickets")
    @GetMapping
    public List<TicketSummaryDTO> myTickets(@AuthenticationPrincipal AuthenticatedUser principal) {
        return ticketService.listMyTickets(principal.id());
    }

    @Operation(summary = "Get one of my tickets (object-level auth enforced)")
    @GetMapping("/{id}")
    public TicketDetailDTO myTicket(@AuthenticationPrincipal AuthenticatedUser principal,
                                    @PathVariable Long id) {
        return ticketService.getMyTicket(principal.id(), id);
    }

    @Operation(summary = "Post a message to one of my tickets")
    @PostMapping("/{id}/messages")
    public TicketDetailDTO addMessage(@AuthenticationPrincipal AuthenticatedUser principal,
                                      @PathVariable Long id,
                                      @Valid @RequestBody CreateMessageRequest request) {
        return ticketService.addMyMessage(principal.id(), id, request);
    }
}
