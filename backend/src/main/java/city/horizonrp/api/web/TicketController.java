package city.horizonrp.api.web;

import city.horizonrp.api.dto.TicketDtos.CreateMessageRequest;
import city.horizonrp.api.dto.TicketDtos.CreateTicketRequest;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * User-side ticket endpoints. Every method resolves tickets through
 * ownership-scoped queries in {@link TicketService} — a user can never read
 * or write another user's ticket regardless of the ID they supply.
 * Staff operations live in {@link StaffTicketController} under /api/staff/**.
 */
@RestController
@RequestMapping("/api/tickets")
@Tag(name = "Support Tickets", description = "User-side support tickets (owner-scoped)")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Open a new support ticket")
    public TicketDetailDto create(@AuthenticationPrincipal AuthenticatedUser actor,
                                  @Valid @RequestBody CreateTicketRequest request) {
        var ticket = ticketService.create(actor, request);
        return TicketDetailDto.from(ticket, ticket.getMessages());
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "The authenticated user's own tickets")
    public List<TicketSummaryDto> myTickets(@AuthenticationPrincipal AuthenticatedUser actor) {
        return ticketService.listOwn(actor).stream().map(TicketSummaryDto::from).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "One of the user's own tickets with its thread (404 for anyone else's)")
    public TicketDetailDto ticket(@AuthenticationPrincipal AuthenticatedUser actor, @PathVariable long id) {
        // BOLA: resolved via findByIdAndUserId; a foreign ID yields 404.
        var ticket = ticketService.getOwn(actor, id);
        return TicketDetailDto.from(ticket, ticketService.getMessages(id));
    }

    @PostMapping("/{id}/messages")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Reply to one's own ticket")
    public MessageDto reply(@AuthenticationPrincipal AuthenticatedUser actor,
                            @PathVariable long id,
                            @Valid @RequestBody CreateMessageRequest request) {
        return MessageDto.from(ticketService.addMessageAsOwner(actor, id, request.body()));
    }
}
