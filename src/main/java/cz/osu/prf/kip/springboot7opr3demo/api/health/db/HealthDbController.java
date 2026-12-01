package cz.osu.prf.kip.springboot7opr3demo.api.health.db;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Health")
public class HealthDbController {

  private final HealthDbUseCase useCase;

  public HealthDbController(HealthDbUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/health-db")
  @SecurityRequirements
  @Operation(summary = "Database connectivity check with response time in ms",
      description = "Returns 200 when the DB responds, 503 when it is not reachable.")
  public ResponseEntity<HealthDbResponse> healthDb() {
    HealthDbResponse response = useCase.processHealthDb();
    return ResponseEntity.status(response.connected() ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE)
        .body(response);
  }
}
