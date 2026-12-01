package cz.osu.prf.kip.springboot7opr3demo.api.auth.verifyemail;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Auth")
public class AuthVerifyEmailController {

  private final AuthVerifyEmailUseCase useCase;

  public AuthVerifyEmailController(AuthVerifyEmailUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/auth/verify-email")
  @SecurityRequirements
  @Operation(summary = "Confirm the e-mail address with the token from the e-mail")
  public AuthVerifyEmailResponse verify(@Valid @RequestBody AuthVerifyEmailRequest request) {
    return useCase.processVerify(request.token());
  }
}
