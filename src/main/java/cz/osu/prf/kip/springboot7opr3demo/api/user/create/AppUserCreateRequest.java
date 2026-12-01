package cz.osu.prf.kip.springboot7opr3demo.api.user.create;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AppUserCreateRequest(
    @NotBlank @Email @Size(max = 255) String email) {
}
