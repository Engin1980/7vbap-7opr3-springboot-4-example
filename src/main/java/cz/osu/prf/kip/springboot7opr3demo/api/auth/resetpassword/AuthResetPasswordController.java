package cz.osu.prf.kip.springboot7opr3demo.api.auth.resetpassword;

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
public class AuthResetPasswordController {

  private final AuthResetPasswordUseCase useCase;

  public AuthResetPasswordController(AuthResetPasswordUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/auth/reset-password")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @SecurityRequirements
  @Operation(summary = "Set a new password with the token from the e-mail; all refresh tokens are revoked")
  public void resetPassword(@Valid @RequestBody AuthResetPasswordRequest request) {
    useCase.processResetPassword(request);
  }
}
