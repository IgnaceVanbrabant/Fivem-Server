package com.redwoodrp.api.web;

import com.redwoodrp.api.service.ApiException;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks/tebex")
public class TebexWebhookController {
    private final String webhookSecret;

    public TebexWebhookController(@Value("${TEBEX_WEBHOOK_SECRET:}") String webhookSecret) {
        this.webhookSecret = webhookSecret;
    }

    @PostMapping
    Map<String, String> receive(
            @RequestHeader(name = "X-Tebex-Signature", required = false) String signature,
            @RequestBody String payload) {
        // Demo integration point only. Production code should compute the HMAC over the raw payload
        // using TEBEX_WEBHOOK_SECRET and only then mark pending orders as paid.
        if (webhookSecret != null && !webhookSecret.isBlank() && (signature == null || signature.isBlank())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid webhook signature");
        }
        return Map.of("status", "accepted_mock");
    }
}
