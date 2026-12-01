package cz.osu.prf.kip.springboot7opr3demo.api.user;

import java.time.Instant;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;

public record AppUserResponse(Long id, String email, AppUserRole role, Instant createdAt) {

  public static AppUserResponse from(AppUser user) {
    return new AppUserResponse(user.getId(), user.getEmail(), user.getRole(), user.getCreatedAt());
  }
}
