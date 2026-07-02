package com.fivemserver.rpdemo.web;

import com.fivemserver.rpdemo.exception.GlobalExceptionHandler;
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
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifies server-side Bean Validation produces a structured 400 response. */
@WebMvcTest(value = TicketController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {JwtAuthenticationFilter.class, CsrfDoubleSubmitFilter.class, RateLimitFilter.class}))
@Import({WebTestSecurityConfig.class, GlobalExceptionHandler.class})
class TicketControllerValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TicketService ticketService;

    private UsernamePasswordAuthenticationToken user() {
        return new UsernamePasswordAuthenticationToken(
                new AuthenticatedUser(1L, "player"), null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }

    @Test
    void createTicket_withBlankFields_returns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .with(authentication(user()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subject\":\"\",\"body\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }
}
