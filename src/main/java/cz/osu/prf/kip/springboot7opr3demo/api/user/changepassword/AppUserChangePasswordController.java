package cz.osu.prf.kip.springboot7opr3demo.api.user.changepassword;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cz.osu.prf.kip.springboot7opr3demo.common.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Users (me)")
public class AppUserChangePasswordController {

  private final AppUserChangePasswordUseCase useCase;

  public AppUserChangePasswordController(AppUserChangePasswordUseCase useCase) {
    this.useCase = useCase;
  }

  @PutMapping("/api/users/me/password")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Change my password (requires the current one); all my refresh tokens are revoked")
  public void changePassword(@Parameter(hidden = true) @AuthenticationPrincipal AuthenticatedUser user,
      @Valid @RequestBody AppUserChangePasswordRequest request) {
    useCase.processChangePassword(user.id(), request);
  }
}
