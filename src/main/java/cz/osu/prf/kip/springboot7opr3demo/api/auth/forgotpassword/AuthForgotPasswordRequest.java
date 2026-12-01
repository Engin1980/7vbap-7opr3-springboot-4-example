package cz.osu.prf.kip.springboot7opr3demo.api.auth.forgotpassword;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthForgotPasswordRequest(@NotBlank @Email @Size(max = 255) String email) {
}
