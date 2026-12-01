package cz.osu.prf.kip.springboot7opr3demo.api.user.changerole;

import java.time.Instant;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;

public record AppUserChangeRoleResponse(Long id, String email, AppUserRole role, Instant createdAt) {

  public static AppUserChangeRoleResponse from(AppUser user) {
    return new AppUserChangeRoleResponse(user.getId(), user.getEmail(), user.getRole(), user.getCreatedAt());
  }
}
