package city.horizonrp.api.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import city.horizonrp.api.repository.SupportMessageRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * End-to-end BOLA/BOPLA regression tests against a REAL PostgreSQL
 * (Testcontainers) with the REAL Flyway schema and REAL security filter
 * chain. The core assertions of this whole project:
 *
 *  - a user cannot fetch another user's ticket or order by manipulating IDs
 *  - a user cannot post into another user's ticket
 *  - a user cannot reach /api/staff/** at all
 *  - a user cannot escalate their own role via the profile endpoint
 *
 * Requires Docker (see backend/README.md). Runs via `mvn verify`.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BolaProtectionIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private SupportMessageRepository messageRepository;

    private String aliceToken;
    private String bobToken;
    private long aliceTicketId;
    private long aliceOrderId;

    @BeforeAll
    void registerTwoUsersAndCreateAliceData() throws Exception {
        aliceToken = register("alice_it", "alice.it@example.com");
        bobToken = register("bob_it", "bob.it@example.com");

        // Alice opens a ticket.
        MvcResult ticketResult = mockMvc.perform(post("/api/tickets")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subject\":\"My car vanished\",\"message\":\"Garage slot 3 is empty.\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        aliceTicketId = objectMapper.readTree(ticketResult.getResponse().getContentAsString()).get("id").asLong();

        // Public catalog endpoints work end-to-end (regression: DTO mapping
        // must not lazy-load past the transaction boundary).
        mockMvc.perform(get("/api/store/items/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categorySlug").value("vehicles"));
        mockMvc.perform(get("/api/store/categories/vehicles/items"))
                .andExpect(status().isOk());

        // Alice buys something (item 1 comes from the V2 seed migration).
        MvcResult orderResult = mockMvc.perform(post("/api/orders/checkout")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lines\":[{\"itemId\":1,\"quantity\":1}]}"))
                .andExpect(status().isCreated())
                .andReturn();
        aliceOrderId = objectMapper.readTree(orderResult.getResponse().getContentAsString()).get("id").asLong();
    }

    private String register(String username, String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"email\":\"" + email
                                + "\",\"password\":\"IntegrationTest1!\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("accessToken").asText();
    }

    // ------------------------------------------------------------------
    // BOLA: tickets
    // ------------------------------------------------------------------

    @Test
    @Order(1)
    void owner_canReadOwnTicket() throws Exception {
        mockMvc.perform(get("/api/tickets/" + aliceTicketId)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subject").value("My car vanished"));
    }

    @Test
    @Order(2)
    void otherUser_cannotReadForeignTicket_byDirectIdManipulation() throws Exception {
        mockMvc.perform(get("/api/tickets/" + aliceTicketId)
                        .header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isNotFound()); // 404, not the data — and not 403 (no existence oracle)
    }

    @Test
    @Order(3)
    void otherUser_cannotPostIntoForeignTicket() throws Exception {
        mockMvc.perform(post("/api/tickets/" + aliceTicketId + "/messages")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"body\":\"injected message\"}"))
                .andExpect(status().isNotFound());

        // And the DB really has no message from Bob in Alice's ticket.
        var messages = messageRepository.findByTicketIdOrderByCreatedAtAsc(aliceTicketId);
        org.assertj.core.api.Assertions.assertThat(messages)
                .noneMatch(m -> m.getBody().equals("injected message"));
    }

    @Test
    @Order(4)
    void ticketList_onlyEverContainsOwnTickets() throws Exception {
        mockMvc.perform(get("/api/tickets").header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    // ------------------------------------------------------------------
    // BOLA: orders
    // ------------------------------------------------------------------

    @Test
    @Order(5)
    void owner_canReadOwnOrder() throws Exception {
        mockMvc.perform(get("/api/orders/" + aliceOrderId)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    @Order(6)
    void otherUser_cannotReadForeignOrder_byDirectIdManipulation() throws Exception {
        mockMvc.perform(get("/api/orders/" + aliceOrderId)
                        .header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isNotFound());
    }

    // ------------------------------------------------------------------
    // Role gates
    // ------------------------------------------------------------------

    @Test
    @Order(7)
    void normalUser_cannotReachStaffEndpoints() throws Exception {
        mockMvc.perform(get("/api/staff/tickets").header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/staff/users").header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/staff/tickets/" + aliceTicketId + "/status")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CLOSED\"}"))
                .andExpect(status().isForbidden());
    }

    // ------------------------------------------------------------------
    // BOPLA / mass assignment
    // ------------------------------------------------------------------

    @Test
    @Order(8)
    void profileUpdate_cannotEscalateRoleOrIdentity_massAssignmentIsIgnored() throws Exception {
        // Bob tries to smuggle privileged fields into the profile update.
        mockMvc.perform(put("/api/users/me")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fivemId\":\"fivem:12345\",\"discordId\":\"bob#001\","
                                + "\"roles\":[\"ROLE_ADMIN\"],\"id\":1,\"email\":\"hijack@example.com\","
                                + "\"enabled\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fivemId").value("fivem:12345"))
                // Unknown fields were simply not bindable: role unchanged, email unchanged.
                .andExpect(jsonPath("$.roles").value(org.hamcrest.Matchers.contains("ROLE_USER")))
                .andExpect(jsonPath("$.email").value("bob.it@example.com"));
    }

    @Test
    @Order(9)
    void selfProfile_neverExposesPasswordHashOrLockoutInternals() throws Exception {
        mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.failedLoginAttempts").doesNotExist())
                .andExpect(jsonPath("$.lockedUntil").doesNotExist());
    }
}
