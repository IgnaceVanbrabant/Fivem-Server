package com.fivemserver.rpdemo.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

/** Public, unauthenticated stub endpoints used by the landing page. */
@RestController
@RequestMapping("/api/public")
@Tag(name = "Public")
public class PublicController {

    private static final int MAX_SLOTS = 128;

    public record ServerStatus(boolean online, int players, int maxPlayers, String queue, Instant checkedAt) {
    }

    @Operation(summary = "Mocked live player count for the landing page")
    @GetMapping("/server-status")
    public ServerStatus serverStatus() {
        // Mocked figures — a real deployment would query the FiveM server.
        int players = ThreadLocalRandom.current().nextInt(60, MAX_SLOTS + 1);
        int queue = Math.max(0, players - 110);
        return new ServerStatus(true, players, MAX_SLOTS, queue + " in queue", Instant.now());
    }
}
