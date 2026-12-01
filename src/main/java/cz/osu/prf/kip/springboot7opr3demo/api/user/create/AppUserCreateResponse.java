package cz.osu.prf.kip.springboot7opr3demo.api.user.create;

import java.time.Instant;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;

public record AppUserCreateResponse(Long id, String email, AppUserRole role, Instant createdAt) {

  public static AppUserCreateResponse from(AppUser user) {
    return new AppUserCreateResponse(user.getId(), user.getEmail(), user.getRole(), user.getCreatedAt());
  }
}
