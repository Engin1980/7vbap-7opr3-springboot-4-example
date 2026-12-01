package cz.osu.prf.kip.springboot7opr3demo.api.auth.verifyemail;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Target of the link in the e-mail. This is a deliberate exception to "write operations use a JSON body":
 * a link clicked in a mail client can only be a GET with a query parameter.
 */
@RestController
@Tag(name = "Auth")
public class AuthVerifyEmailLinkController {

  private final AuthVerifyEmailUseCase useCase;

  public AuthVerifyEmailLinkController(AuthVerifyEmailUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/api/auth/verify-email")
  @SecurityRequirements
  @Operation(summary = "Confirm the e-mail address (the link from the e-mail), same result as the POST variant")
  public AuthVerifyEmailResponse verify(@RequestParam(required = false) String token) {
    return useCase.processVerify(token);
  }
}
