package cz.osu.prf.kip.springboot7opr3demo.api.link.detail;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import cz.osu.prf.kip.springboot7opr3demo.common.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Links")
public class LinkDetailController {

  private final LinkDetailUseCase useCase;

  public LinkDetailController(LinkDetailUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/api/links/{id}")
  @Operation(summary = "Detail of my link")
  public LinkDetailResponse detail(@Parameter(hidden = true) @AuthenticationPrincipal AuthenticatedUser user,
      @PathVariable Long id) {
    return useCase.processDetail(user.id(), id);
  }
}
