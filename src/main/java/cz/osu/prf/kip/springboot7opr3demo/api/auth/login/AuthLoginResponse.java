package cz.osu.prf.kip.springboot7opr3demo.api.auth.login;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;

/** Login result: access + refresh token plus basic info about the user. */
public record AuthLoginResponse(
    String accessToken,
    String tokenType,
    long expiresInSeconds,
    String refreshToken,
    long refreshExpiresInSeconds,
    UserInfo user) {

  public record UserInfo(Long id, String email, AppUserRole role) {
  }

  public static AuthLoginResponse of(String accessToken, long expiresInSeconds, String refreshToken,
      long refreshExpiresInSeconds, AppUser user) {
    return new AuthLoginResponse(accessToken, "Bearer", expiresInSeconds, refreshToken, refreshExpiresInSeconds,
        new UserInfo(user.getId(), user.getEmail(), user.getRole()));
  }
}
