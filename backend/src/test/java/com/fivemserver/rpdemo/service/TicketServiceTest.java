package com.fivemserver.rpdemo.service;

import com.fivemserver.rpdemo.domain.SupportTicket;
import com.fivemserver.rpdemo.domain.TicketStatus;
import com.fivemserver.rpdemo.domain.User;
import com.fivemserver.rpdemo.dto.ticket.CreateMessageRequest;
import com.fivemserver.rpdemo.dto.ticket.TicketDetailDTO;
import com.fivemserver.rpdemo.exception.NotFoundException;
import com.fivemserver.rpdemo.repository.SupportTicketRepository;
import com.fivemserver.rpdemo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the authorization-critical ticket service logic. These focus
 * on the object-level ownership behaviour independent of the web/DB layers.
 */
@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private SupportTicketRepository ticketRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private TicketService ticketService;

    private User owner;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setUsername("owner");
        owner.setEmail("owner@example.com");
        owner.setDisplayName("Owner");
    }

    @Test
    void getMyTicket_returnsTicket_whenScopedQueryMatches() {
        SupportTicket ticket = new SupportTicket();
        ticket.setUser(owner);
        ticket.setSubject("Help");
        when(ticketRepository.findByIdAndUser_Id(10L, 1L)).thenReturn(Optional.of(ticket));

        TicketDetailDTO dto = ticketService.getMyTicket(1L, 10L);

        assertThat(dto.subject()).isEqualTo("Help");
    }

    @Test
    void getMyTicket_throwsNotFound_whenOwnershipScopedQueryReturnsEmpty() {
        // Simulates user 2 attempting to read user 1's ticket id — the
        // ownership-scoped query returns empty, so a 404 is raised.
        when(ticketRepository.findByIdAndUser_Id(10L, 2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketService.getMyTicket(2L, 10L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void canAccess_reflectsOwnershipScopedQuery() {
        when(ticketRepository.findByIdAndUser_Id(10L, 1L)).thenReturn(Optional.of(new SupportTicket()));
        when(ticketRepository.findByIdAndUser_Id(10L, 2L)).thenReturn(Optional.empty());

        assertThat(ticketService.canAccess(1L, 10L)).isTrue();
        assertThat(ticketService.canAccess(2L, 10L)).isFalse();
    }

    @Test
    void replyAsStaff_marksMessageFromStaff_andAudits() {
        SupportTicket ticket = new SupportTicket();
        ticket.setUser(owner);
        ticket.setStatus(TicketStatus.OPEN);
        User staff = new User();
        staff.setUsername("staff");
        staff.setDisplayName("Staff");

        when(ticketRepository.findById(10L)).thenReturn(Optional.of(ticket));
        when(userRepository.findById(5L)).thenReturn(Optional.of(staff));

        TicketDetailDTO dto = ticketService.replyAsStaff(5L, 10L, new CreateMessageRequest("On it!"));

        assertThat(dto.messages()).hasSize(1);
        assertThat(dto.messages().get(0).fromStaff()).isTrue();
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.PENDING);
        verify(auditService).record(any(), any(), any(), any(), any());
    }
}
