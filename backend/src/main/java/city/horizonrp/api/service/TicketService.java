package city.horizonrp.api.service;

import city.horizonrp.api.domain.SupportMessage;
import city.horizonrp.api.domain.SupportTicket;
import city.horizonrp.api.dto.TicketDtos.CreateTicketRequest;
import city.horizonrp.api.repository.SupportMessageRepository;
import city.horizonrp.api.repository.SupportTicketRepository;
import city.horizonrp.api.security.AuthenticatedUser;
import city.horizonrp.api.service.exception.ConflictException;
import city.horizonrp.api.service.exception.NotFoundException;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * All ticket access flows through this service, which owns the object-level
 * authorization rules (BOLA prevention):
 *
 * <ul>
 *   <li>Regular users resolve tickets exclusively through ownership-scoped
 *       repository queries ({@code findByIdAndUserId}) — there is no code
 *       path that loads someone else's ticket for a non-staff caller.</li>
 *   <li>Staff access goes through the *Staff methods, which are additionally
 *       gated by {@code @PreAuthorize("hasAnyRole('STAFF','ADMIN')")} at the
 *       controller and re-checked here (defense in depth).</li>
 *   <li>Non-owned resources yield 404, never 403, so IDs cannot be
 *       enumerated.</li>
 * </ul>
 */
@Service
public class TicketService {

    private final SupportTicketRepository ticketRepository;
    private final SupportMessageRepository messageRepository;
    private final UserService userService;
    private final AuditService auditService;

    public TicketService(SupportTicketRepository ticketRepository, SupportMessageRepository messageRepository,
                         UserService userService, AuditService auditService) {
        this.ticketRepository = ticketRepository;
        this.messageRepository = messageRepository;
        this.userService = userService;
        this.auditService = auditService;
    }

    /** Object-level access predicate, usable from @PreAuthorize SpEL if desired. */
    @Transactional(readOnly = true)
    public boolean canAccess(AuthenticatedUser actor, long ticketId) {
        if (actor.isStaff()) {
            return ticketRepository.existsById(ticketId);
        }
        return ticketRepository.findByIdAndUserId(ticketId, actor.id()).isPresent();
    }

    @Transactional
    public SupportTicket create(AuthenticatedUser actor, CreateTicketRequest request) {
        SupportTicket ticket = new SupportTicket();
        ticket.setUser(userService.getById(actor.id()));
        ticket.setSubject(request.subject().trim());

        SupportMessage first = new SupportMessage();
        first.setSender(ticket.getUser());
        first.setFromStaff(false);
        first.setBody(request.message());
        ticket.addMessage(first);

        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public List<SupportTicket> listOwn(AuthenticatedUser actor) {
        return ticketRepository.findByUserIdOrderByUpdatedAtDesc(actor.id());
    }

    /** Owner-only fetch. The WHERE user_id = :id clause lives in the repository query. */
    @Transactional(readOnly = true)
    public SupportTicket getOwn(AuthenticatedUser actor, long ticketId) {
        return ticketRepository.findByIdAndUserId(ticketId, actor.id())
                .orElseThrow(() -> new NotFoundException("Ticket not found."));
    }

    @Transactional(readOnly = true)
    public List<SupportMessage> getMessages(long ticketId) {
        return messageRepository.findByTicketIdOrderByCreatedAtAsc(ticketId);
    }

    /** User replying to their own ticket. Ownership enforced via getOwn(). */
    @Transactional
    public SupportMessage addMessageAsOwner(AuthenticatedUser actor, long ticketId, String body) {
        SupportTicket ticket = getOwn(actor, ticketId);
        if (ticket.getStatus() == SupportTicket.Status.CLOSED) {
            throw new ConflictException("This ticket is closed.");
        }
        SupportMessage message = new SupportMessage();
        message.setTicket(ticket);
        message.setSender(userService.getById(actor.id()));
        message.setFromStaff(false);
        message.setBody(body);
        // A user reply moves the ticket back to OPEN so staff see it needs attention.
        ticket.setStatus(SupportTicket.Status.OPEN);
        return messageRepository.save(message);
    }

    // ------------------------------------------------------------------
    // Staff paths — role re-checked in-service (defense in depth: route
    // rules and @PreAuthorize already enforce it upstream).
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<SupportTicket> listAllAsStaff(AuthenticatedUser actor, SupportTicket.Status status) {
        requireStaff(actor);
        return status == null
                ? ticketRepository.findAllByOrderByUpdatedAtDesc()
                : ticketRepository.findByStatusOrderByUpdatedAtDesc(status);
    }

    @Transactional
    public SupportTicket getAsStaff(AuthenticatedUser actor, long ticketId) {
        requireStaff(actor);
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found."));
        auditService.record(actor, "TICKET_VIEWED", "SUPPORT_TICKET", ticketId, null);
        return ticket;
    }

    @Transactional
    public SupportMessage replyAsStaff(AuthenticatedUser actor, long ticketId, String body) {
        requireStaff(actor);
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found."));
        SupportMessage message = new SupportMessage();
        message.setTicket(ticket);
        message.setSender(userService.getById(actor.id()));
        message.setFromStaff(true);
        message.setBody(body);
        ticket.setStatus(SupportTicket.Status.PENDING); // awaiting user response
        auditService.record(actor, "TICKET_REPLIED", "SUPPORT_TICKET", ticketId, null);
        return messageRepository.save(message);
    }

    @Transactional
    public SupportTicket updateStatusAsStaff(AuthenticatedUser actor, long ticketId, SupportTicket.Status status) {
        requireStaff(actor);
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found."));
        ticket.setStatus(status);
        auditService.record(actor, "TICKET_STATUS_CHANGED", "SUPPORT_TICKET", ticketId, "status=" + status);
        return ticket;
    }

    private void requireStaff(AuthenticatedUser actor) {
        if (!actor.isStaff()) {
            throw new AccessDeniedException("Staff role required.");
        }
    }
}
