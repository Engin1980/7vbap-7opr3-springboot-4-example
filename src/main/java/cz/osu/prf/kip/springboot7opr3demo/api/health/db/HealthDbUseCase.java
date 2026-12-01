package cz.osu.prf.kip.springboot7opr3demo.api.health.db;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class HealthDbUseCase {

  private final JdbcTemplate jdbcTemplate;

  public HealthDbUseCase(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  public HealthDbResponse processHealthDb() {
    long start = System.nanoTime();
    try {
      jdbcTemplate.queryForObject("SELECT 1", Integer.class);
      return new HealthDbResponse(true, elapsedMs(start), null);
    } catch (Exception ex) {
      return new HealthDbResponse(false, elapsedMs(start), "Database is not reachable");
    }
  }

  private static long elapsedMs(long startNanos) {
    return (System.nanoTime() - startNanos) / 1_000_000;
  }
}
