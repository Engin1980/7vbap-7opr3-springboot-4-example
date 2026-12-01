package cz.osu.prf.kip.springboot7opr3demo.api.auth.register;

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
public class AuthRegisterController {

  private final AuthRegisterUseCase useCase;

  public AuthRegisterController(AuthRegisterUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/api/auth/register")
  @ResponseStatus(HttpStatus.CREATED)
  @SecurityRequirements
  @Operation(summary = "Register a new user (role USER, password stored as bcrypt hash)")
  public AuthRegisterResponse register(@Valid @RequestBody AuthRegisterRequest request) {
    return useCase.processRegister(request);
  }
}
