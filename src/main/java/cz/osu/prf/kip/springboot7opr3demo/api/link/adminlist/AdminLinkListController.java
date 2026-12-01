package cz.osu.prf.kip.springboot7opr3demo.api.link.adminlist;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import cz.osu.prf.kip.springboot7opr3demo.common.paging.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Links (admin)")
public class AdminLinkListController {

  private final AdminLinkListUseCase useCase;

  public AdminLinkListController(AdminLinkListUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/api/admin/links")
  @Operation(summary = "All links of all users: paged, sortable, searchable")
  public PageResponse<AdminLinkListResponse> list(@Valid @ParameterObject AdminLinkListRequest request) {
    return useCase.processList(request);
  }
}
