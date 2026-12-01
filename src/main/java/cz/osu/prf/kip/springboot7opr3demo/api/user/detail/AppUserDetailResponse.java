package cz.osu.prf.kip.springboot7opr3demo.api.user.detail;

import java.time.Instant;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;

public record AppUserDetailResponse(Long id, String email, AppUserRole role, boolean emailVerified,
    Instant createdAt) {

  public static AppUserDetailResponse from(AppUser user) {
    return new AppUserDetailResponse(user.getId(), user.getEmail(), user.getRole(), user.isEmailVerified(),
        user.getCreatedAt());
  }
}
