package com.fivemserver.rpdemo.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fivemserver.rpdemo.dto.auth.RegisterRequest;
import com.fivemserver.rpdemo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end BOLA/object-level-authorization regression tests against a real
 * PostgreSQL instance (Testcontainers). Proves a user cannot reach another
 * user's ticket or order via direct id manipulation, nor hit staff endpoints.
 *
 * <p>Requires Docker to be available (skipped otherwise by the failsafe/CI setup).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class BolaRegressionIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("app.jwt.secret", () -> "integration-test-secret-key-32-bytes-min-length!!");
        // Seed the catalogue so orders can be created; alice/bob are distinct
        // from the seeded demo accounts (unique usernames per run).
        registry.add("app.security.seed-demo-data", () -> "true");
        registry.add("app.security.cookie-secure", () -> "false");
    }

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AuthService authService;
    @Autowired
    private ObjectMapper objectMapper;

    private String tokenA;
    private String tokenB;

    @BeforeEach
    void registerUsers() {
        long suffix = System.nanoTime();
        tokenA = register("alice" + suffix);
        tokenB = register("bob" + suffix);
    }

    private String register(String username) {
        RegisterRequest req = new RegisterRequest(username, username + "@example.com", "password1234", username);
        return authService.register(req).response().accessToken();
    }

    private long createTicketAs(String token) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/tickets")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subject\":\"My car is stuck\",\"body\":\"Please help\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }

    private long createOrderAs(String token) throws Exception {
        MvcResult items = mockMvc.perform(get("/api/store/items"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode arr = objectMapper.readTree(items.getResponse().getContentAsString());
        long itemId = arr.get(0).get("id").asLong();
        MvcResult result = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"storeItemId\":" + itemId + ",\"quantity\":1}]}"))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void user_cannotReadAnotherUsersTicket_returns404() throws Exception {
        long ticketId = createTicketAs(tokenA);

        // Owner can read it.
        mockMvc.perform(get("/api/tickets/" + ticketId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());

        // A different user gets 404 (existence not leaked), not the ticket data.
        mockMvc.perform(get("/api/tickets/" + ticketId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
    }

    @Test
    void user_cannotPostMessageToAnotherUsersTicket_returns404() throws Exception {
        long ticketId = createTicketAs(tokenA);

        mockMvc.perform(post("/api/tickets/" + ticketId + "/messages")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"body\":\"let me in\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void normalUser_cannotAccessStaffTicketEndpoints_returns403() throws Exception {
        long ticketId = createTicketAs(tokenA);

        mockMvc.perform(get("/api/staff/tickets").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/staff/tickets/" + ticketId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
    }

    @Test
    void user_cannotReadAnotherUsersOrder_returns404() throws Exception {
        long orderId = createOrderAs(tokenA);

        mockMvc.perform(get("/api/orders/" + orderId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/orders/" + orderId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
    }

    @Test
    void unauthenticated_requestToProtectedEndpoint_returns401() throws Exception {
        mockMvc.perform(get("/api/tickets"))
                .andExpect(status().isUnauthorized());
    }
}
