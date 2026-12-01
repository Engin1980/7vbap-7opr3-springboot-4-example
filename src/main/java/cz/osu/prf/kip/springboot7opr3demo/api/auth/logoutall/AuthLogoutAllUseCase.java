package cz.osu.prf.kip.springboot7opr3demo.api.auth.logoutall;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.services.RefreshTokenService;

@Service
public class AuthLogoutAllUseCase {

  private static final Logger log = LoggerFactory.getLogger(AuthLogoutAllUseCase.class);

  private final RefreshTokenService refreshTokenService;

  public AuthLogoutAllUseCase(RefreshTokenService refreshTokenService) {
    this.refreshTokenService = refreshTokenService;
  }

  /** Revokes every refresh token of the user. Access tokens already issued stay valid until they expire. */
  @Transactional
  public void processLogoutAll(Long userId) {
    refreshTokenService.revokeAll(userId);
    log.info("User id={} logged out from all devices", userId);
  }
}
