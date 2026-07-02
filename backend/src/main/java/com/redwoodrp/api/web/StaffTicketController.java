package com.redwoodrp.api.web;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff/tickets")
@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
public class StaffTicketController {
    private final TicketService ticketService;

    public StaffTicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    List<TicketDto> list(@RequestParam(required = false) String status) {
        return ticketService.staffList(status);
    }

    @GetMapping("/{id}")
    TicketDto get(@AuthenticationPrincipal AuthenticatedUser staff, @PathVariable UUID id) {
        return ticketService.staffView(staff.id(), id);
    }

    @PostMapping("/{id}/messages")
    TicketDto reply(
            @AuthenticationPrincipal AuthenticatedUser staff,
            @PathVariable UUID id,
            @Valid @RequestBody SendMessageRequest request) {
        return ticketService.staffReply(staff.id(), id, request);
    }
}
