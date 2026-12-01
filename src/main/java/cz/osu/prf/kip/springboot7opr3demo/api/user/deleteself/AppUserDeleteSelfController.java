package cz.osu.prf.kip.springboot7opr3demo.api.user.deleteself;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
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
public class AppUserDeleteSelfController {

  private final AppUserDeleteSelfUseCase useCase;

  public AppUserDeleteSelfController(AppUserDeleteSelfUseCase useCase) {
    this.useCase = useCase;
  }

  @DeleteMapping("/api/users/me")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Delete my account with all my links (requires my password; not for administrators)")
  public void deleteSelf(@Parameter(hidden = true) @AuthenticationPrincipal AuthenticatedUser user,
      @Valid @RequestBody AppUserDeleteSelfRequest request) {
    useCase.processDeleteSelf(user.id(), request);
  }
}
