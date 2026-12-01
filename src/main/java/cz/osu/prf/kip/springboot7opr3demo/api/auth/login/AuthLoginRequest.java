package cz.osu.prf.kip.springboot7opr3demo.api.auth.login;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthLoginRequest(
    @NotBlank @Size(max = 255) String email,
    @NotBlank @Size(max = 255) String password) {
}
