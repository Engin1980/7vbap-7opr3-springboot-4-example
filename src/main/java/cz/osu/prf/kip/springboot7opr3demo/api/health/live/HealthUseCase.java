package cz.osu.prf.kip.springboot7opr3demo.api.health.live;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class HealthUseCase {

  private final String applicationName;

  public HealthUseCase(@Value("${spring.application.name}") String applicationName) {
    this.applicationName = applicationName;
  }

  public HealthResponse processHealth() {
    return new HealthResponse("UP", applicationName, Instant.now());
  }
}
