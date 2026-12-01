package cz.osu.prf.kip.springboot7opr3demo.api.link.adminuserlist;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import cz.osu.prf.kip.springboot7opr3demo.common.paging.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Links (admin)")
public class AdminUserLinkListController {

  private final AdminUserLinkListUseCase useCase;

  public AdminUserLinkListController(AdminUserLinkListUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/api/admin/users/{userId}/links")
  @Operation(summary = "Links of one user: paged, sortable, searchable")
  public PageResponse<AdminUserLinkListResponse> list(@PathVariable Long userId,
      @Valid @ParameterObject AdminUserLinkListRequest request) {
    return useCase.processList(userId, request);
  }
}
