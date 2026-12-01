package cz.osu.prf.kip.springboot7opr3demo.api.user.deleteself;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AppUserDeleteSelfRequest(@NotBlank @Size(max = 255) String password) {
}
