package com.redwoodrp.api.web;

import com.redwoodrp.api.dto.TicketDtos.CreateTicketRequest;
import com.redwoodrp.api.dto.TicketDtos.SendMessageRequest;
import com.redwoodrp.api.dto.TicketDtos.TicketDto;
import com.redwoodrp.api.security.AuthenticatedUser;
import com.redwoodrp.api.service.TicketService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    TicketDto create(@AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody CreateTicketRequest request) {
        return ticketService.create(user.id(), request);
    }

    @GetMapping
    List<TicketDto> mine(@AuthenticationPrincipal AuthenticatedUser user) {
        return ticketService.mine(user.id());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ticketService.canAccess(authentication, #id)")
    TicketDto get(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
        return ticketService.getForUser(user.id(), id);
    }

    @PostMapping("/{id}/messages")
    @PreAuthorize("@ticketService.canAccess(authentication, #id)")
    TicketDto reply(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id, @Valid @RequestBody SendMessageRequest request) {
        return ticketService.addUserMessage(user.id(), id, request);
    }
}
