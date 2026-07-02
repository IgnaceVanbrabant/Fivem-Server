package city.horizonrp.api.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import city.horizonrp.api.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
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
 * Full auth lifecycle against a real Postgres: register -> refresh rotation
 * -> old-token reuse rejection -> account lockout after repeated failures.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
class AuthFlowIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;

    @Test
    void refreshTokenRotation_invalidatesThePreviousToken() throws Exception {
        MvcResult registration = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"rotator\",\"email\":\"rotator@example.com\","
                                + "\"password\":\"IntegrationTest1!\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        Cookie firstRefresh = registration.getResponse().getCookie("hrz_refresh");
        assertThat(firstRefresh).isNotNull();
        assertThat(firstRefresh.isHttpOnly()).isTrue();

        // Password is stored as a BCrypt hash, never plaintext.
        var stored = userRepository.findByUsernameIgnoreCase("rotator").orElseThrow();
        assertThat(stored.getPasswordHash()).startsWith("$2a$12$").doesNotContain("IntegrationTest1!");

        // First refresh succeeds and returns a NEW cookie value.
        MvcResult refreshed = mockMvc.perform(post("/api/auth/refresh").cookie(firstRefresh))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        Cookie secondRefresh = refreshed.getResponse().getCookie("hrz_refresh");
        assertThat(secondRefresh.getValue()).isNotEqualTo(firstRefresh.getValue());

        // Replaying the rotated (old) token is rejected...
        mockMvc.perform(post("/api/auth/refresh").cookie(firstRefresh))
                .andExpect(status().isUnauthorized());

        // ...and reuse detection revoked the whole session family, so even
        // the newest token is now dead.
        mockMvc.perform(post("/api/auth/refresh").cookie(secondRefresh))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void repeatedFailedLogins_lockTheAccount() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"lockme\",\"email\":\"lockme@example.com\","
                                + "\"password\":\"IntegrationTest1!\"}"))
                .andExpect(status().isCreated());

        // 5 wrong passwords (the configured max) -> lockout.
        // Stay under the 10/min per-IP rate limit; MockMvc uses one IP.
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"usernameOrEmail\":\"lockme\",\"password\":\"wrong-password\"}"))
                    .andExpect(status().isUnauthorized());
        }

        // Correct password is now rejected with the lockout response.
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usernameOrEmail\":\"lockme\",\"password\":\"IntegrationTest1!\"}"))
                .andExpect(status().isTooManyRequests());

        var locked = userRepository.findByUsernameIgnoreCase("lockme").orElseThrow();
        assertThat(locked.getLockedUntil()).isNotNull();
    }
}
