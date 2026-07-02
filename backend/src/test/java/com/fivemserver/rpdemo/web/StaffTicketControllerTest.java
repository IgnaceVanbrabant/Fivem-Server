package com.fivemserver.rpdemo.web;

import com.fivemserver.rpdemo.security.AuthenticatedUser;
import com.fivemserver.rpdemo.security.CsrfDoubleSubmitFilter;
import com.fivemserver.rpdemo.security.JwtAuthenticationFilter;
import com.fivemserver.rpdemo.security.RateLimitFilter;
import com.fivemserver.rpdemo.service.TicketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies method-level role gating on the staff ticket endpoints. A normal
 * user is forbidden; staff is allowed — enforced by @PreAuthorize, not just by
 * URL rules.
 */
@WebMvcTest(value = StaffTicketController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {JwtAuthenticationFilter.class, CsrfDoubleSubmitFilter.class, RateLimitFilter.class}))
@Import(WebTestSecurityConfig.class)
class StaffTicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TicketService ticketService;

    private UsernamePasswordAuthenticationToken auth(Long id, String role) {
        AuthenticatedUser principal = new AuthenticatedUser(id, "u" + id);
        return new UsernamePasswordAuthenticationToken(
                principal, null, List.of(new SimpleGrantedAuthority(role)));
    }

    @Test
    void normalUser_cannotListAllTickets() throws Exception {
        mockMvc.perform(get("/api/staff/tickets").with(authentication(auth(1L, "ROLE_USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void staff_canListAllTickets() throws Exception {
        when(ticketService.listAllTickets(null)).thenReturn(List.of());
        mockMvc.perform(get("/api/staff/tickets").with(authentication(auth(5L, "ROLE_STAFF"))))
                .andExpect(status().isOk());
    }

    @Test
    void admin_canListAllTickets() throws Exception {
        when(ticketService.listAllTickets(null)).thenReturn(List.of());
        mockMvc.perform(get("/api/staff/tickets").with(authentication(auth(9L, "ROLE_ADMIN"))))
                .andExpect(status().isOk());
    }
}
