package com.redwoodrp.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.redwoodrp.api.repository.SupportTicketRepository;
import com.redwoodrp.api.repository.UserRepository;
import com.redwoodrp.api.security.AuthenticatedUser;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

class TicketServiceTest {
    private final SupportTicketRepository ticketRepository = mock(SupportTicketRepository.class);
    private final TicketService ticketService = new TicketService(
            ticketRepository,
            mock(UserRepository.class),
            mock(DtoMapper.class),
            mock(AuditService.class));

    @Test
    void userAccessChecksRepositoryOwnership() {
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        when(ticketRepository.existsByIdAndUserId(ticketId, userId)).thenReturn(false);

        boolean allowed = ticketService.canAccess(auth(userId, "ROLE_USER"), ticketId);

        assertThat(allowed).isFalse();
        verify(ticketRepository).existsByIdAndUserId(ticketId, userId);
    }

    @Test
    void staffAccessBypassesOwnershipForStaffNamespaceUse() {
        UUID staffId = UUID.randomUUID();

        boolean allowed = ticketService.canAccess(auth(staffId, "ROLE_STAFF"), UUID.randomUUID());

        assertThat(allowed).isTrue();
    }

    private TestingAuthenticationToken auth(UUID userId, String role) {
        AuthenticatedUser principal = new AuthenticatedUser(
                userId,
                "user@example.com",
                "hash",
                List.of(new SimpleGrantedAuthority(role)));
        return new TestingAuthenticationToken(principal, null, principal.authorities());
    }
}
