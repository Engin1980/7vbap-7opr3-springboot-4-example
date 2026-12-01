package cz.osu.prf.kip.springboot7opr3demo.api.health.live;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Health")
public class HealthController {

  private final HealthUseCase useCase;

  public HealthController(HealthUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/health")
  @SecurityRequirements
  @Operation(summary = "Application liveness check")
  public HealthResponse health() {
    return useCase.processHealth();
  }
}
