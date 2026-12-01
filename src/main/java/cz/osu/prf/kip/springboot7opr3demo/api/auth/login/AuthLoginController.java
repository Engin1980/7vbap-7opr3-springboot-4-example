package cz.osu.prf.kip.springboot7opr3demo.api.auth.login;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Auth")
public class AuthLoginController {

  private final AuthLoginUseCase useCase;

  public AuthLoginController(AuthLoginUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/auth/login")
  @SecurityRequirements
  @Operation(summary = "Log in with e-mail and password, returns a JWT access token")
  public AuthLoginResponse login(@Valid @RequestBody AuthLoginRequest request) {
    return useCase.processLogin(request);
  }
}
