package city.horizonrp.api.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import city.horizonrp.api.config.SecurityConfig;
import city.horizonrp.api.config.SecurityProperties;
import city.horizonrp.api.domain.Role;
import city.horizonrp.api.domain.User;
import city.horizonrp.api.security.AuthRateLimitFilter;
import city.horizonrp.api.security.JwtAuthFilter;
import city.horizonrp.api.security.JwtService;
import city.horizonrp.api.service.AuthService;
import city.horizonrp.api.service.exception.AuthenticationFailedException;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = AuthController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, AuthRateLimitFilter.class, JwtService.class})
@EnableConfigurationProperties(SecurityProperties.class)
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private AuthService authService;

    private AuthService.AuthResult result() {
        User user = new User();
        user.setId(1L);
        user.setUsername("alice");
        user.setEmail("alice@example.com");
        user.getRoles().add(new Role(Role.USER));
        return new AuthService.AuthResult(user, "access-jwt", "raw-refresh-token");
    }

    @Test
    void register_returns201_withAccessTokenAndHttpOnlyRefreshCookie() throws Exception {
        when(authService.register(any())).thenReturn(result());
        when(authService.refreshTokenTtlSeconds()).thenReturn(1209600L);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"email\":\"alice@example.com\",\"password\":\"CorrectHorse9!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("access-jwt"))
                .andExpect(jsonPath("$.user.username").value("alice"))
                // The refresh token never appears in the body — cookie only.
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andExpect(cookie().httpOnly("hrz_refresh", true))
                .andExpect(cookie().value("hrz_refresh", "raw-refresh-token"))
                .andExpect(header().string("Set-Cookie", Matchers.containsString("SameSite=Strict")))
                .andExpect(header().string("Set-Cookie", Matchers.containsString("Path=/api/auth")));
    }

    @Test
    void register_rejectsWeakOrMalformedInput_serverSide() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"x\",\"email\":\"not-an-email\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.username").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void login_failure_isGeneric401() throws Exception {
        when(authService.login(any())).thenThrow(new AuthenticationFailedException());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usernameOrEmail\":\"alice\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid credentials."));
    }

    @Test
    void refresh_withoutCookie_is401() throws Exception {
        mockMvc.perform(post("/api/auth/refresh"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refresh_fromForeignOrigin_isRejected() throws Exception {
        mockMvc.perform(post("/api/auth/refresh")
                        .header("Origin", "https://evil.example.com"))
                .andExpect(status().isForbidden()); // blocked by CORS before reaching the controller
    }

    @Test
    void logout_clearsCookie() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("hrz_refresh", 0));
    }

    @Test
    void loginEndpoint_isRateLimited_perIp() throws Exception {
        when(authService.login(any())).thenThrow(new AuthenticationFailedException());

        // Use a dedicated client IP so this test's bucket is not shared with
        // the other login tests in this class.
        var fromIsolatedIp = (org.springframework.test.web.servlet.request.RequestPostProcessor)
                request -> {
                    request.setRemoteAddr("203.0.113.77");
                    return request;
                };

        // The Bucket4j filter allows 10 login attempts/min per IP.
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(post("/api/auth/login")
                            .with(fromIsolatedIp)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"usernameOrEmail\":\"alice\",\"password\":\"wrong\"}"))
                    .andExpect(status().isUnauthorized());
        }
        mockMvc.perform(post("/api/auth/login")
                        .with(fromIsolatedIp)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usernameOrEmail\":\"alice\",\"password\":\"wrong\"}"))
                .andExpect(status().isTooManyRequests());
    }
}
