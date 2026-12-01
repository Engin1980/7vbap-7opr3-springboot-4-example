package cz.osu.prf.kip.springboot7opr3demo.api.auth.register;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AuthRegisterRequest(
    @NotBlank @Email @Size(max = 255) String email,

    @NotBlank
    @Size(min = 8, max = 72, message = "must have 8 to 72 characters")
    @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).+$", message = "must contain at least one letter and one digit")
    String password) {
}
