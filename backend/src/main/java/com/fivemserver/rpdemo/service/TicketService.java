package com.fivemserver.rpdemo.service;

import com.fivemserver.rpdemo.domain.SupportMessage;
import com.fivemserver.rpdemo.domain.SupportTicket;
import com.fivemserver.rpdemo.domain.TicketStatus;
import com.fivemserver.rpdemo.domain.User;
import com.fivemserver.rpdemo.dto.ticket.CreateMessageRequest;
import com.fivemserver.rpdemo.dto.ticket.CreateTicketRequest;
import com.fivemserver.rpdemo.dto.ticket.TicketDetailDTO;
import com.fivemserver.rpdemo.dto.ticket.TicketSummaryDTO;
import com.fivemserver.rpdemo.exception.NotFoundException;
import com.fivemserver.rpdemo.repository.SupportTicketRepository;
import com.fivemserver.rpdemo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Support-ticket business logic. This service is where the BOLA/object-level
 * authorization rules live and are re-checked (defense in depth) on top of the
 * ownership-scoped repository queries and the Spring Security role gates.
 */
@Service
public class TicketService {

    private final SupportTicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public TicketService(SupportTicketRepository ticketRepository,
                         UserRepository userRepository,
                         AuditService auditService) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    // ============================ USER SIDE ============================

    @Transactional
    public TicketDetailDTO createTicket(Long userId, CreateTicketRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        SupportTicket ticket = new SupportTicket();
        ticket.setUser(user);
        ticket.setSubject(request.subject().trim());
        ticket.setStatus(TicketStatus.OPEN);

        SupportMessage first = new SupportMessage();
        first.setSender(user);
        first.setFromStaff(false);
        first.setBody(request.body().trim());
        ticket.addMessage(first);

        ticketRepository.save(ticket);
        return TicketDetailDTO.from(ticket);
    }

    @Transactional(readOnly = true)
    public List<TicketSummaryDTO> listMyTickets(Long userId) {
        return ticketRepository.findByUser_IdOrderByUpdatedAtDesc(userId).stream()
                .map(TicketSummaryDTO::from)
                .toList();
    }

    /**
     * Ownership-scoped read. The repository query enforces
     * {@code WHERE user_id = :userId} so another user's ticket id yields a 404,
     * never that user's data.
     */
    @Transactional(readOnly = true)
    public TicketDetailDTO getMyTicket(Long userId, Long ticketId) {
        SupportTicket ticket = ticketRepository.findByIdAndUser_Id(ticketId, userId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
        return TicketDetailDTO.from(ticket);
    }

    @Transactional
    public TicketDetailDTO addMyMessage(Long userId, Long ticketId, CreateMessageRequest request) {
        SupportTicket ticket = ticketRepository.findByIdAndUser_Id(ticketId, userId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
        User user = ticket.getUser();

        SupportMessage message = new SupportMessage();
        message.setSender(user);
        message.setFromStaff(false);
        message.setBody(request.body().trim());
        ticket.addMessage(message);
        // Re-open a resolved thread when the user replies.
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            ticket.setStatus(TicketStatus.OPEN);
        }
        return TicketDetailDTO.from(ticket);
    }

    /**
     * Reusable ownership predicate. Can be called from a {@code @PreAuthorize}
     * SpEL expression, e.g. {@code @PreAuthorize("@ticketService.canAccess(...)")}.
     */
    @Transactional(readOnly = true)
    public boolean canAccess(Long userId, Long ticketId) {
        return ticketRepository.findByIdAndUser_Id(ticketId, userId).isPresent();
    }

    // ============================ STAFF SIDE ============================
    // These methods are only reachable through /api/staff/** endpoints that are
    // gated by hasRole('STAFF'|'ADMIN'). They audit-log every privileged action.

    @Transactional(readOnly = true)
    public List<TicketSummaryDTO> listAllTickets(TicketStatus statusFilter) {
        List<SupportTicket> tickets = (statusFilter == null)
                ? ticketRepository.findAllByOrderByUpdatedAtDesc()
                : ticketRepository.findByStatusOrderByUpdatedAtDesc(statusFilter);
        return tickets.stream().map(TicketSummaryDTO::from).toList();
    }

    @Transactional
    public TicketDetailDTO getTicketAsStaff(Long staffUserId, Long ticketId) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
        auditService.record(staffUserId, "TICKET_VIEW", "support_ticket", ticketId,
                "Staff viewed ticket owned by user " + ticket.getUser().getId());
        return TicketDetailDTO.from(ticket);
    }

    @Transactional
    public TicketDetailDTO replyAsStaff(Long staffUserId, Long ticketId, CreateMessageRequest request) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
        User staff = userRepository.findById(staffUserId)
                .orElseThrow(() -> new NotFoundException("Staff user not found"));

        SupportMessage message = new SupportMessage();
        message.setSender(staff);
        message.setFromStaff(true);
        message.setBody(request.body().trim());
        ticket.addMessage(message);
        ticket.setAssignedStaff(staff);
        if (ticket.getStatus() == TicketStatus.OPEN) {
            ticket.setStatus(TicketStatus.PENDING);
        }

        auditService.record(staffUserId, "TICKET_REPLY", "support_ticket", ticketId,
                "Staff replied to ticket owned by user " + ticket.getUser().getId());
        return TicketDetailDTO.from(ticket);
    }

    @Transactional
    public TicketDetailDTO updateStatusAsStaff(Long staffUserId, Long ticketId, TicketStatus status) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
        TicketStatus previous = ticket.getStatus();
        ticket.setStatus(status);
        auditService.record(staffUserId, "TICKET_STATUS_CHANGE", "support_ticket", ticketId,
                "Status " + previous + " -> " + status);
        return TicketDetailDTO.from(ticket);
    }
}
