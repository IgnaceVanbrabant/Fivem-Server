package com.redwoodrp.api.service;

import com.redwoodrp.api.domain.AppUser;
import com.redwoodrp.api.domain.SupportMessage;
import com.redwoodrp.api.domain.SupportTicket;
import com.redwoodrp.api.dto.TicketDtos.CreateTicketRequest;
import com.redwoodrp.api.dto.TicketDtos.SendMessageRequest;
import com.redwoodrp.api.dto.TicketDtos.TicketDto;
import com.redwoodrp.api.repository.SupportTicketRepository;
import com.redwoodrp.api.repository.UserRepository;
import com.redwoodrp.api.security.AuthenticatedUser;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketService {
    private final SupportTicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final DtoMapper mapper;
    private final AuditService auditService;

    public TicketService(
            SupportTicketRepository ticketRepository,
            UserRepository userRepository,
            DtoMapper mapper,
            AuditService auditService) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.auditService = auditService;
    }

    @Transactional
    public TicketDto create(UUID userId, CreateTicketRequest request) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        SupportTicket ticket = new SupportTicket(user, request.subject());
        ticket.addMessage(new SupportMessage(user, false, request.body()));
        return mapper.toTicketDto(ticketRepository.save(ticket));
    }

    @Transactional(readOnly = true)
    public List<TicketDto> mine(UUID userId) {
        return ticketRepository.findAllByUserIdOrderByIdDesc(userId).stream().map(mapper::toTicketDto).toList();
    }

    @Transactional(readOnly = true)
    public TicketDto getForUser(UUID userId, UUID ticketId) {
        SupportTicket ticket = ticketRepository.findWithMessagesByIdAndUserId(ticketId, userId)
                .orElseThrow(() -> new AccessDeniedException("Ticket not accessible"));
        return mapper.toTicketDto(ticket);
    }

    @Transactional
    public TicketDto addUserMessage(UUID userId, UUID ticketId, SendMessageRequest request) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        SupportTicket ticket = ticketRepository.findWithMessagesByIdAndUserId(ticketId, userId)
                .orElseThrow(() -> new AccessDeniedException("Ticket not accessible"));
        ticket.addMessage(new SupportMessage(user, false, request.body()));
        return mapper.toTicketDto(ticket);
    }

    @Transactional(readOnly = true)
    public List<TicketDto> staffList(String status) {
        List<SupportTicket> tickets = status == null || status.isBlank()
                ? ticketRepository.findAllByOrderByIdDesc()
                : ticketRepository.findAllByStatusOrderByIdDesc(status);
        return tickets.stream().map(mapper::toTicketDto).toList();
    }

    @Transactional
    public TicketDto staffView(UUID staffId, UUID ticketId) {
        SupportTicket ticket = ticketRepository.findWithMessagesById(ticketId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ticket not found"));
        auditService.record(staffId, "ticket.view", "support_ticket", ticketId, "{}");
        return mapper.toTicketDto(ticket);
    }

    @Transactional
    public TicketDto staffReply(UUID staffId, UUID ticketId, SendMessageRequest request) {
        AppUser staff = userRepository.findById(staffId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        SupportTicket ticket = ticketRepository.findWithMessagesById(ticketId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ticket not found"));
        ticket.addMessage(new SupportMessage(staff, true, request.body()));
        ticket.setStatus("pending");
        auditService.record(staffId, "ticket.reply", "support_ticket", ticketId, "{}");
        return mapper.toTicketDto(ticket);
    }

    @Transactional(readOnly = true)
    public boolean canAccess(Authentication authentication, UUID ticketId) {
        AuthenticatedUser principal = (AuthenticatedUser) authentication.getPrincipal();
        boolean staff = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_STAFF")
                        || authority.getAuthority().equals("ROLE_ADMIN"));
        return staff || ticketRepository.existsByIdAndUserId(ticketId, principal.id());
    }
}
