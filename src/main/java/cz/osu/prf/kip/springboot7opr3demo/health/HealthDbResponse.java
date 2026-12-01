package cz.osu.prf.kip.springboot7opr3demo.health;

public record HealthDbResponse(boolean connected, long responseTimeMs, String error) {
}
