package cz.osu.prf.kip.springboot7opr3demo.api.auth.refresh;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthRefreshRequest(@NotBlank @Size(max = 2048) String refreshToken) {
}
