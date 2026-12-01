package cz.osu.prf.kip.springboot7opr3demo.api.auth.logout;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.services.RefreshTokenService;

@Service
public class AuthLogoutUseCase {

  private final RefreshTokenService refreshTokenService;

  public AuthLogoutUseCase(RefreshTokenService refreshTokenService) {
    this.refreshTokenService = refreshTokenService;
  }

  /**
   * Revokes the given refresh token if it belongs to the authenticated user. Unknown tokens and tokens
   * of other users are silently ignored, so the endpoint reveals nothing and is idempotent.
   */
  @Transactional
  public void processLogout(Long authenticatedUserId, AuthLogoutRequest request) {
    refreshTokenService.find(request.refreshToken())
        .filter(token -> token.getUserId().equals(authenticatedUserId))
        .ifPresent(refreshTokenService::revokeIfActive);
  }
}
