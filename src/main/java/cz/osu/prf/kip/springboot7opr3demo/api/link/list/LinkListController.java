package cz.osu.prf.kip.springboot7opr3demo.api.link.list;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import cz.osu.prf.kip.springboot7opr3demo.common.paging.PageResponse;
import cz.osu.prf.kip.springboot7opr3demo.common.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Links")
public class LinkListController {

  private final LinkListUseCase useCase;

  public LinkListController(LinkListUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/api/links")
  @Operation(summary = "My links: paged, sortable, searchable (contains in title or URL)")
  public PageResponse<LinkListResponse> list(
      @Parameter(hidden = true) @AuthenticationPrincipal AuthenticatedUser user,
      @Valid @ParameterObject LinkListRequest request) {
    return useCase.processList(user.id(), request);
  }
}
