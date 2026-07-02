package city.horizonrp.api.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import city.horizonrp.api.config.SecurityConfig;
import city.horizonrp.api.config.SecurityProperties;
import city.horizonrp.api.domain.Role;
import city.horizonrp.api.security.AuthRateLimitFilter;
import city.horizonrp.api.security.JwtAuthFilter;
import city.horizonrp.api.security.JwtService;
import city.horizonrp.api.service.TicketService;
import city.horizonrp.api.service.exception.NotFoundException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Route-level and method-level security for the ticket API:
 * anonymous -> 401, normal user on staff routes -> 403, foreign ticket -> 404.
 */
@WebMvcTest(controllers = {TicketController.class, StaffTicketController.class})
@Import({SecurityConfig.class, JwtAuthFilter.class, AuthRateLimitFilter.class, JwtService.class})
@EnableConfigurationProperties(SecurityProperties.class)
@ActiveProfiles("test")
class TicketControllerSecurityTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtService jwtService;
    @Autowired private SecurityProperties props; // ensure properties bind in slice test

    @MockitoBean private TicketService ticketService;

    private String userToken() {
        return jwtService.issueAccessToken(1L, "regular_user", List.of(Role.USER));
    }

    private String staffToken() {
        return jwtService.issueAccessToken(2L, "staff_member", List.of(Role.USER, Role.STAFF));
    }

    @Test
    void anonymousRequests_get401() throws Exception {
        mockMvc.perform(get("/api/tickets"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/staff/tickets"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void garbageBearerToken_isTreatedAsAnonymous() throws Exception {
        mockMvc.perform(get("/api/tickets").header("Authorization", "Bearer not.a.jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void normalUser_cannotReachStaffTicketList() throws Exception {
        mockMvc.perform(get("/api/staff/tickets").header("Authorization", "Bearer " + userToken()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(
                        "You do not have permission to access this resource."));
    }

    @Test
    void normalUser_cannotReplyThroughStaffEndpoint() throws Exception {
        mockMvc.perform(post("/api/staff/tickets/1/messages")
                        .header("Authorization", "Bearer " + userToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"body\":\"sneaky staff reply\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void staffUser_canListAllTickets() throws Exception {
        when(ticketService.listAllAsStaff(any(), eq(null))).thenReturn(List.of());

        mockMvc.perform(get("/api/staff/tickets").header("Authorization", "Bearer " + staffToken()))
                .andExpect(status().isOk());
    }

    @Test
    void foreignTicketId_returns404_notTheOtherUsersData() throws Exception {
        // Service resolves via findByIdAndUserId and throws NotFound for foreign IDs.
        when(ticketService.getOwn(any(), anyLong())).thenThrow(new NotFoundException("Ticket not found."));

        mockMvc.perform(get("/api/tickets/999").header("Authorization", "Bearer " + userToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Ticket not found."));
    }

    @Test
    void ticketCreation_validatesInputServerSide() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .header("Authorization", "Bearer " + userToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subject\":\"\",\"message\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.subject").exists())
                .andExpect(jsonPath("$.fieldErrors.message").exists());
    }

    @Test
    void securityHeaders_arePresent() throws Exception {
        mockMvc.perform(get("/api/tickets"))
                .andExpect(result -> {
                    var response = result.getResponse();
                    assert "nosniff".equals(response.getHeader("X-Content-Type-Options"));
                    assert "DENY".equals(response.getHeader("X-Frame-Options"));
                    assert response.getHeader("Content-Security-Policy") != null;
                    assert "no-referrer".equals(response.getHeader("Referrer-Policy"));
                });
    }
}
