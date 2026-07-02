package com.fivemserver.rpdemo.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fivemserver.rpdemo.config.AppProperties;
import com.fivemserver.rpdemo.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/**
 * Integration point for real Tebex payment webhooks.
 *
 * <p><b>SCOPE NOTE:</b> This is a DEMO. Actual payment processing is mocked —
 * checkout on the site creates a PENDING order and this endpoint flips it to
 * PAID. The HMAC signature-verification logic below is a realistic STUB showing
 * where a production integration would validate the {@code X-Signature} header
 * against the shared Tebex webhook secret; it is intentionally not wired to a
 * live Tebex account.
 */
@RestController
@RequestMapping("/api/webhooks/tebex")
@Tag(name = "Webhooks")
public class TebexWebhookController {

    private static final Logger log = LoggerFactory.getLogger(TebexWebhookController.class);

    private final OrderService orderService;
    private final AppProperties props;
    private final ObjectMapper objectMapper;

    public TebexWebhookController(OrderService orderService, AppProperties props, ObjectMapper objectMapper) {
        this.orderService = orderService;
        this.props = props;
        this.objectMapper = objectMapper;
    }

    @Operation(summary = "Tebex payment webhook (signature verification stubbed, payment mocked)")
    @PostMapping
    public ResponseEntity<Void> handle(@RequestHeader(name = "X-Signature", required = false) String signature,
                                       @RequestBody(required = false) String rawBody) {
        String body = rawBody == null ? "" : rawBody;
        String secret = props.getTebex().getWebhookSecret();
        if (secret != null && !secret.isBlank()) {
            // In production, reject any request whose signature does not match.
            String expected = hmacSha256(body, secret);
            if (signature == null || !constantTimeEquals(signature, expected)) {
                log.warn("Rejected Tebex webhook: invalid signature");
                return ResponseEntity.status(401).build();
            }
        } else {
            log.info("Tebex webhook secret not configured — accepting mock webhook (demo mode)");
        }

        String reference = extractPaymentReference(body);
        if (reference != null && !reference.isBlank()) {
            orderService.markPaidByReference(reference);
            log.info("Marked order paid via mock webhook, reference={}", reference);
        }
        return ResponseEntity.ok().build();
    }

    private String extractPaymentReference(String body) {
        if (body.isBlank()) {
            return null;
        }
        try {
            JsonNode node = objectMapper.readTree(body);
            JsonNode ref = node.get("paymentReference");
            return ref == null ? null : ref.asText(null);
        } catch (Exception e) {
            log.warn("Unable to parse Tebex webhook body");
            return null;
        }
    }

    private static String hmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Unable to compute HMAC", e);
        }
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
