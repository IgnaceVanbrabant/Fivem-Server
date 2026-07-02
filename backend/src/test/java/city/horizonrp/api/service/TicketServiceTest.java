package city.horizonrp.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import city.horizonrp.api.domain.Role;
import city.horizonrp.api.domain.SupportMessage;
import city.horizonrp.api.domain.SupportTicket;
import city.horizonrp.api.domain.User;
import city.horizonrp.api.repository.SupportMessageRepository;
import city.horizonrp.api.repository.SupportTicketRepository;
import city.horizonrp.api.security.AuthenticatedUser;
import city.horizonrp.api.service.exception.ConflictException;
import city.horizonrp.api.service.exception.NotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

/**
 * Unit tests for the object-level authorization rules in TicketService —
 * the heart of the BOLA prevention design.
 */
@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    private static final AuthenticatedUser OWNER = new AuthenticatedUser(1L, "owner", List.of(Role.USER));
    private static final AuthenticatedUser OTHER_USER = new AuthenticatedUser(2L, "other", List.of(Role.USER));
    private static final AuthenticatedUser STAFF = new AuthenticatedUser(3L, "staff", List.of(Role.USER, Role.STAFF));

    @Mock private SupportTicketRepository ticketRepository;
    @Mock private SupportMessageRepository messageRepository;
    @Mock private UserService userService;
    @Mock private AuditService auditService;

    @InjectMocks private TicketService ticketService;

    private SupportTicket ticketOwnedBy(long userId) {
        User user = new User();
        user.setId(userId);
        user.setUsername("owner");
        SupportTicket ticket = new SupportTicket();
        ticket.setId(10L);
        ticket.setUser(user);
        ticket.setSubject("Help");
        return ticket;
    }

    @Test
    void getOwn_returnsTicket_whenCallerOwnsIt() {
        SupportTicket ticket = ticketOwnedBy(OWNER.id());
        when(ticketRepository.findByIdAndUserId(10L, OWNER.id())).thenReturn(Optional.of(ticket));

        assertThat(ticketService.getOwn(OWNER, 10L)).isSameAs(ticket);
    }

    @Test
    void getOwn_throwsNotFound_whenTicketBelongsToAnotherUser() {
        // Ownership-scoped query returns empty for a foreign caller.
        when(ticketRepository.findByIdAndUserId(10L, OTHER_USER.id())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketService.getOwn(OTHER_USER, 10L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void canAccess_deniesNonOwner_allowsOwnerAndStaff() {
        when(ticketRepository.findByIdAndUserId(10L, OWNER.id()))
                .thenReturn(Optional.of(ticketOwnedBy(OWNER.id())));
        when(ticketRepository.findByIdAndUserId(10L, OTHER_USER.id())).thenReturn(Optional.empty());
        when(ticketRepository.existsById(10L)).thenReturn(true);

        assertThat(ticketService.canAccess(OWNER, 10L)).isTrue();
        assertThat(ticketService.canAccess(OTHER_USER, 10L)).isFalse();
        assertThat(ticketService.canAccess(STAFF, 10L)).isTrue();
    }

    @Test
    void addMessageAsOwner_throwsNotFound_forForeignTicket() {
        when(ticketRepository.findByIdAndUserId(10L, OTHER_USER.id())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketService.addMessageAsOwner(OTHER_USER, 10L, "hi"))
                .isInstanceOf(NotFoundException.class);
        verify(messageRepository, never()).save(any());
    }

    @Test
    void addMessageAsOwner_rejectsClosedTicket() {
        SupportTicket ticket = ticketOwnedBy(OWNER.id());
        ticket.setStatus(SupportTicket.Status.CLOSED);
        when(ticketRepository.findByIdAndUserId(10L, OWNER.id())).thenReturn(Optional.of(ticket));

        assertThatThrownBy(() -> ticketService.addMessageAsOwner(OWNER, 10L, "hi"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void addMessageAsOwner_reopensTicketAndSavesMessage() {
        SupportTicket ticket = ticketOwnedBy(OWNER.id());
        ticket.setStatus(SupportTicket.Status.PENDING);
        User owner = ticket.getUser();
        when(ticketRepository.findByIdAndUserId(10L, OWNER.id())).thenReturn(Optional.of(ticket));
        when(userService.getById(OWNER.id())).thenReturn(owner);
        when(messageRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SupportMessage message = ticketService.addMessageAsOwner(OWNER, 10L, "any update?");

        assertThat(message.isFromStaff()).isFalse();
        assertThat(ticket.getStatus()).isEqualTo(SupportTicket.Status.OPEN);
    }

    @Test
    void staffMethods_rejectCallersWithoutStaffRole_evenIfControllerGateWasBypassed() {
        // Defense in depth: even if route rules and @PreAuthorize were
        // misconfigured, the service still refuses.
        assertThatThrownBy(() -> ticketService.listAllAsStaff(OWNER, null))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> ticketService.getAsStaff(OWNER, 10L))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> ticketService.replyAsStaff(OWNER, 10L, "hello"))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> ticketService.updateStatusAsStaff(OWNER, 10L, SupportTicket.Status.CLOSED))
                .isInstanceOf(AccessDeniedException.class);
        verify(ticketRepository, never()).findById(anyLong());
    }

    @Test
    void getAsStaff_returnsAnyTicket_andWritesAuditLog() {
        SupportTicket ticket = ticketOwnedBy(OWNER.id());
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(ticket));

        assertThat(ticketService.getAsStaff(STAFF, 10L)).isSameAs(ticket);
        verify(auditService).record(STAFF, "TICKET_VIEWED", "SUPPORT_TICKET", 10L, null);
    }

    @Test
    void replyAsStaff_marksMessageFromStaff_setsPending_andAudits() {
        SupportTicket ticket = ticketOwnedBy(OWNER.id());
        User staffUser = new User();
        staffUser.setId(STAFF.id());
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(ticket));
        when(userService.getById(STAFF.id())).thenReturn(staffUser);
        when(messageRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SupportMessage message = ticketService.replyAsStaff(STAFF, 10L, "We are on it");

        assertThat(message.isFromStaff()).isTrue();
        assertThat(ticket.getStatus()).isEqualTo(SupportTicket.Status.PENDING);
        verify(auditService).record(STAFF, "TICKET_REPLIED", "SUPPORT_TICKET", 10L, null);
    }
}
