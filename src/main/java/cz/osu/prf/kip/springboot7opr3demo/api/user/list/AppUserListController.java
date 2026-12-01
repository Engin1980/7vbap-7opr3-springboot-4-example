package cz.osu.prf.kip.springboot7opr3demo.api.user.list;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Users (admin)")
public class AppUserListController {

  private final AppUserListUseCase useCase;

  public AppUserListController(AppUserListUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/api/admin/users")
  @Operation(summary = "List all users (pagination arrives in step 4)")
  public List<AppUserListResponse> list() {
    return useCase.processList();
  }
}
