package cz.osu.prf.kip.springboot7opr3demo.api.auth.resendverification;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Auth")
public class AuthResendVerificationController {

  private final AuthResendVerificationUseCase useCase;

  public AuthResendVerificationController(AuthResendVerificationUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/auth/resend-verification")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @SecurityRequirements
  @Operation(summary = "Send the confirmation e-mail again (always 202, at most once per minute per user)")
  public AuthResendVerificationResponse resend(@Valid @RequestBody AuthResendVerificationRequest request) {
    return useCase.processResend(request);
  }
}
