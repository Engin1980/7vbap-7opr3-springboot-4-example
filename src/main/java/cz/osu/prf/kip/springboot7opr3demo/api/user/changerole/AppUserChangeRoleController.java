package cz.osu.prf.kip.springboot7opr3demo.api.user.changerole;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cz.osu.prf.kip.springboot7opr3demo.common.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Users (admin)")
public class AppUserChangeRoleController {

  private final AppUserChangeRoleUseCase useCase;

  public AppUserChangeRoleController(AppUserChangeRoleUseCase useCase) {
    this.useCase = useCase;
  }

  @PutMapping("/api/admin/users/{id}/role")
  @Operation(summary = "Promote a user to ADMIN or demote them to USER (not yourself, not the last administrator)")
  public AppUserChangeRoleResponse changeRole(
      @Parameter(hidden = true) @AuthenticationPrincipal AuthenticatedUser admin,
      @PathVariable Long id, @Valid @RequestBody AppUserChangeRoleRequest request) {
    return useCase.processChangeRole(admin.id(), id, request);
  }
}
