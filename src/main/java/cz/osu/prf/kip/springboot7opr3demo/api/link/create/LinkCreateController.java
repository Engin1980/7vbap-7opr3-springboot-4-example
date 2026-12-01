package cz.osu.prf.kip.springboot7opr3demo.api.link.create;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cz.osu.prf.kip.springboot7opr3demo.common.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Links")
public class LinkCreateController {

  private final LinkCreateUseCase useCase;

  public LinkCreateController(LinkCreateUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/links")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Add a favorite link to my list")
  public LinkCreateResponse create(@Parameter(hidden = true) @AuthenticationPrincipal AuthenticatedUser user,
      @Valid @RequestBody LinkCreateRequest request) {
    return useCase.processCreate(user.id(), request);
  }
}
