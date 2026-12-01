package cz.osu.prf.kip.springboot7opr3demo.api.auth.verifyemail;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthVerifyEmailRequest(@NotBlank @Size(max = 255) String token) {
}
