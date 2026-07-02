package city.horizonrp.api.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Mocked live server status for the landing page. A real deployment would
 * query the FiveM server list API (or the server's /players.json endpoint)
 * and cache the result briefly.
 */
@RestController
@RequestMapping("/api/server")
@Tag(name = "Server", description = "Public server status (mocked for this demo)")
public class ServerStatusController {

    private static final int MAX_PLAYERS = 256;

    @GetMapping("/status")
    @Operation(summary = "Mocked live player count")
    public Map<String, Object> status() {
        // Deterministic day-cycle curve so the number looks alive but stable
        // between quick refreshes: low at night, peaks in the evening.
        int minuteOfDay = LocalTime.now(ZoneOffset.UTC).toSecondOfDay() / 60;
        double phase = (minuteOfDay / 1440.0) * 2 * Math.PI;
        int players = (int) Math.round(140 + 90 * Math.sin(phase - Math.PI / 2));
        return Map.of(
                "online", true,
                "players", players,
                "maxPlayers", MAX_PLAYERS,
                "queue", Math.max(0, players - 220),
                "timestamp", Instant.now().toString());
    }
}
