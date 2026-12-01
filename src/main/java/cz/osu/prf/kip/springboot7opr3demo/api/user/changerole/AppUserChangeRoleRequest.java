package cz.osu.prf.kip.springboot7opr3demo.api.user.changerole;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;
import jakarta.validation.constraints.NotNull;

public record AppUserChangeRoleRequest(@NotNull AppUserRole role) {
}
