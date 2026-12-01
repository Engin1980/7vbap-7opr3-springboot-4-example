package cz.osu.prf.kip.springboot7opr3demo.api.user.create;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Users (admin)")
public class AppUserCreateController {

  private final AppUserCreateUseCase useCase;

  public AppUserCreateController(AppUserCreateUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/admin/users")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Create a user (no password yet)")
  public AppUserCreateResponse create(@Valid @RequestBody AppUserCreateRequest request) {
    return useCase.processCreate(request);
  }
}
