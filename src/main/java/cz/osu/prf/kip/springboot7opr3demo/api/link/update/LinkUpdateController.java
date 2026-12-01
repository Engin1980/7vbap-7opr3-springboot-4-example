package cz.osu.prf.kip.springboot7opr3demo.api.link.update;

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
@Tag(name = "Links")
public class LinkUpdateController {

  private final LinkUpdateUseCase useCase;

  public LinkUpdateController(LinkUpdateUseCase useCase) {
    this.useCase = useCase;
  }

  @PutMapping("/api/links/{id}")
  @Operation(summary = "Edit my link (title and URL)")
  public LinkUpdateResponse update(@Parameter(hidden = true) @AuthenticationPrincipal AuthenticatedUser user,
      @PathVariable Long id, @Valid @RequestBody LinkUpdateRequest request) {
    return useCase.processUpdate(user.id(), id, request);
  }
}
