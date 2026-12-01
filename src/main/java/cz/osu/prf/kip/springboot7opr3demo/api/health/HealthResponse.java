package cz.osu.prf.kip.springboot7opr3demo.api.health;

import java.time.Instant;

public record HealthResponse(String status, String application, Instant timestamp) {
}
