package cz.osu.prf.kip.springboot7opr3demo.api.auth.forgotpassword;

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
public class AuthForgotPasswordController {

  private final AuthForgotPasswordUseCase useCase;

  public AuthForgotPasswordController(AuthForgotPasswordUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/auth/forgot-password")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @SecurityRequirements
  @Operation(summary = "Send an e-mail with a link to reset a forgotten password (always 202, at most once per minute)")
  public AuthForgotPasswordResponse forgotPassword(@Valid @RequestBody AuthForgotPasswordRequest request) {
    return useCase.processForgotPassword(request);
  }
}
