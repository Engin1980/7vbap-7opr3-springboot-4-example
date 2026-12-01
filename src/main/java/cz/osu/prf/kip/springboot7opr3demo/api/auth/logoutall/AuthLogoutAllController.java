package cz.osu.prf.kip.springboot7opr3demo.api.auth.logoutall;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cz.osu.prf.kip.springboot7opr3demo.common.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Auth")
public class AuthLogoutAllController {

  private final AuthLogoutAllUseCase useCase;

  public AuthLogoutAllController(AuthLogoutAllUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/auth/logout-all")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Log out from all devices: revokes all my refresh tokens")
  public void logoutAll(@Parameter(hidden = true) @AuthenticationPrincipal AuthenticatedUser user) {
    useCase.processLogoutAll(user.id());
  }
}
