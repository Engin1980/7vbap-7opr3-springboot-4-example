package cz.osu.prf.kip.springboot7opr3demo.api.user.list;

import java.time.Instant;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;

public record AppUserListResponse(Long id, String email, AppUserRole role, Instant createdAt) {

  public static AppUserListResponse from(AppUser user) {
    return new AppUserListResponse(user.getId(), user.getEmail(), user.getRole(), user.getCreatedAt());
  }
}
