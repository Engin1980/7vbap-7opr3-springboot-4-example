package cz.osu.prf.kip.springboot7opr3demo.api.auth.refresh;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Auth")
public class AuthRefreshController {

  private final AuthRefreshUseCase useCase;

  public AuthRefreshController(AuthRefreshUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/auth/refresh")
  @SecurityRequirements
  @Operation(summary = "Exchange a refresh token for a new access token (the refresh token is rotated)")
  public AuthRefreshResponse refresh(@Valid @RequestBody AuthRefreshRequest request) {
    return useCase.processRefresh(request);
  }
}
