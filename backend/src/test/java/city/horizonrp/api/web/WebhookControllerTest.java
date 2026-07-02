package city.horizonrp.api.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import city.horizonrp.api.config.SecurityConfig;
import city.horizonrp.api.config.SecurityProperties;
import city.horizonrp.api.security.AuthRateLimitFilter;
import city.horizonrp.api.security.JwtAuthFilter;
import city.horizonrp.api.security.JwtService;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = WebhookController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, AuthRateLimitFilter.class, JwtService.class})
@EnableConfigurationProperties(SecurityProperties.class)
@ActiveProfiles("test")
class WebhookControllerTest {

    private static final String SECRET = "test-webhook-secret"; // matches application-test.yml

    @Autowired private MockMvc mockMvc;

    @Test
    void webhook_withValidSignature_isAccepted() throws Exception {
        String body = "{\"type\":\"payment.completed\",\"basket\":\"abc\"}";
        mockMvc.perform(post("/api/webhooks/tebex")
                        .header("X-Signature", hmac(body))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }

    @Test
    void webhook_withBadSignature_isRejected() throws Exception {
        mockMvc.perform(post("/api/webhooks/tebex")
                        .header("X-Signature", "deadbeef")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"payment.completed\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void webhook_withoutSignature_isRejected() throws Exception {
        mockMvc.perform(post("/api/webhooks/tebex")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    private String hmac(String body) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
    }
}
