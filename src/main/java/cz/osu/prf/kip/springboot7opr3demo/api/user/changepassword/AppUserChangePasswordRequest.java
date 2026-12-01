package cz.osu.prf.kip.springboot7opr3demo.api.user.changepassword;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AppUserChangePasswordRequest(
    @NotBlank @Size(max = 255) String currentPassword,

    @NotBlank
    @Size(min = 8, max = 72, message = "must have 8 to 72 characters")
    @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).+$", message = "must contain at least one letter and one digit")
    String newPassword) {
}
