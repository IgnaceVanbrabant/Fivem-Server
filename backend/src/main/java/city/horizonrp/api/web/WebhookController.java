package city.horizonrp.api.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * INTEGRATION POINT (stub): a real Tebex deployment would register this URL
 * as its webhook endpoint. Signature verification is implemented (HMAC-SHA256
 * over the raw body, constant-time comparison), but the payload handling is
 * intentionally a no-op — actual payment processing is out of scope for this
 * demo. Real flow: validate signature -> look up PENDING order by basket
 * reference -> mark PAID -> grant in-game entitlements.
 */
@RestController
@RequestMapping("/api/webhooks")
@Tag(name = "Webhooks", description = "Tebex payment webhook (stubbed for this demo)")
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    private final String webhookSecret;

    public WebhookController(@Value("${app.webhooks.tebex-secret}") String webhookSecret) {
        this.webhookSecret = webhookSecret;
    }

    @PostMapping("/tebex")
    @Operation(summary = "Tebex webhook receiver — HMAC-SHA256 signature verified, processing stubbed")
    public ResponseEntity<Map<String, String>> tebex(
            @RequestHeader(name = "X-Signature", required = false) String signature,
            @RequestBody String rawBody) {
        if (signature == null || !verifySignature(rawBody, signature)) {
            // Generic 401: never explain to callers why verification failed.
            return ResponseEntity.status(401).body(Map.of("error", "invalid signature"));
        }
        // Out of scope for the demo: parse payload, resolve the PENDING order,
        // mark it PAID and enqueue entitlement delivery.
        log.info("Tebex webhook accepted (payload processing is mocked in this demo)");
        return ResponseEntity.ok(Map.of("status", "accepted"));
    }

    private boolean verifySignature(String body, String providedSignature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String expected = HexFormat.of().formatHex(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
            return MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    providedSignature.toLowerCase().getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            return false;
        }
    }
}
