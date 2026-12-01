package cz.osu.prf.kip.springboot7opr3demo.api.link.delete;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cz.osu.prf.kip.springboot7opr3demo.common.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Links")
public class LinkDeleteController {

  private final LinkDeleteUseCase useCase;

  public LinkDeleteController(LinkDeleteUseCase useCase) {
    this.useCase = useCase;
  }

  @DeleteMapping("/api/links/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Delete my link")
  public void delete(@Parameter(hidden = true) @AuthenticationPrincipal AuthenticatedUser user,
      @PathVariable Long id) {
    useCase.processDelete(user.id(), id);
  }
}
