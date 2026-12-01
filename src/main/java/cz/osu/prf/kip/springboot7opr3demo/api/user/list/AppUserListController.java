package cz.osu.prf.kip.springboot7opr3demo.api.user.list;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import cz.osu.prf.kip.springboot7opr3demo.common.paging.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Users (admin)")
public class AppUserListController {

  private final AppUserListUseCase useCase;

  public AppUserListController(AppUserListUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/api/admin/users")
  @Operation(summary = "Paged list of users with optional e-mail search and sorting")
  public PageResponse<AppUserListResponse> list(@Valid @ParameterObject AppUserListRequest request) {
    return useCase.processList(request);
  }
}
