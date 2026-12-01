package cz.osu.prf.kip.springboot7opr3demo.api.auth.register;

import java.time.Instant;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;

public record AuthRegisterResponse(Long id, String email, AppUserRole role, Instant createdAt) {

  public static AuthRegisterResponse from(AppUser user) {
    return new AuthRegisterResponse(user.getId(), user.getEmail(), user.getRole(), user.getCreatedAt());
  }
}
