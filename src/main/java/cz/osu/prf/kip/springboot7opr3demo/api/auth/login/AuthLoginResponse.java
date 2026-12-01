package cz.osu.prf.kip.springboot7opr3demo.api.auth.login;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;

/** Login result: the access token plus basic info about the user. */
public record AuthLoginResponse(
    String accessToken,
    String tokenType,
    long expiresInSeconds,
    UserInfo user) {

  public record UserInfo(Long id, String email, AppUserRole role) {
  }

  public static AuthLoginResponse of(String accessToken, long expiresInSeconds, AppUser user) {
    return new AuthLoginResponse(accessToken, "Bearer", expiresInSeconds,
        new UserInfo(user.getId(), user.getEmail(), user.getRole()));
  }
}
