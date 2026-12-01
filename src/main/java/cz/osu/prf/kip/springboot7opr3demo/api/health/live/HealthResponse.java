package cz.osu.prf.kip.springboot7opr3demo.api.health.live;

import java.time.Instant;

public record HealthResponse(String status, String application, Instant timestamp) {
}
