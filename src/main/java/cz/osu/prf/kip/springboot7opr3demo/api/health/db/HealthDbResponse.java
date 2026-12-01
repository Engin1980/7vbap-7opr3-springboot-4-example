package cz.osu.prf.kip.springboot7opr3demo.api.health.db;

public record HealthDbResponse(boolean connected, long responseTimeMs, String error) {
}
