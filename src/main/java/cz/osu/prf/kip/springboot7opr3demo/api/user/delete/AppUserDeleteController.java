package cz.osu.prf.kip.springboot7opr3demo.api.user.delete;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cz.osu.prf.kip.springboot7opr3demo.common.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Users (admin)")
public class AppUserDeleteController {

  private final AppUserDeleteUseCase useCase;

  public AppUserDeleteController(AppUserDeleteUseCase useCase) {
    this.useCase = useCase;
  }

  @DeleteMapping("/api/admin/users/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Delete a user with their links (not yourself, not the last administrator)")
  public void delete(@Parameter(hidden = true) @AuthenticationPrincipal AuthenticatedUser admin,
      @PathVariable Long id) {
    useCase.processDelete(admin.id(), id);
  }
}
