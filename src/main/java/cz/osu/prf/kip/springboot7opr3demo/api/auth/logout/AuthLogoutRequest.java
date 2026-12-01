package cz.osu.prf.kip.springboot7opr3demo.api.auth.logout;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthLogoutRequest(@NotBlank @Size(max = 2048) String refreshToken) {
}
