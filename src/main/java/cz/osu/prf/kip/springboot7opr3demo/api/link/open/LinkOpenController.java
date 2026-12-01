package cz.osu.prf.kip.springboot7opr3demo.api.link.open;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import cz.osu.prf.kip.springboot7opr3demo.common.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Links")
public class LinkOpenController {

  private final LinkOpenUseCase useCase;

  public LinkOpenController(LinkOpenUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/links/{id}/open")
  @Operation(summary = "Open my link: increments its click counter by 1")
  public LinkOpenResponse open(@Parameter(hidden = true) @AuthenticationPrincipal AuthenticatedUser user,
      @PathVariable Long id) {
    return useCase.processOpen(user.id(), id);
  }
}
