package cz.osu.prf.kip.springboot7opr3demo.api.user.detail;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Users (admin)")
public class AppUserDetailController {

  private final AppUserDetailUseCase useCase;

  public AppUserDetailController(AppUserDetailUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/api/admin/users/{id}")
  @Operation(summary = "Detail of a user")
  public AppUserDetailResponse detail(@PathVariable Long id) {
    return useCase.processDetail(id);
  }
}
