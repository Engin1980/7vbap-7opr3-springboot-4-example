package cz.osu.prf.kip.springboot7opr3demo.api.auth.refresh;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.ForbiddenException;
import cz.osu.prf.kip.springboot7opr3demo.common.error.UnauthorizedException;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.model.RefreshToken;
import cz.osu.prf.kip.springboot7opr3demo.services.JwtService;
import cz.osu.prf.kip.springboot7opr3demo.services.RefreshTokenService;

@Service
public class AuthRefreshUseCase {

  private static final Logger log = LoggerFactory.getLogger(AuthRefreshUseCase.class);

  private final JwtService jwtService;
  private final RefreshTokenService refreshTokenService;
  private final AppUserRepository userRepository;

  public AuthRefreshUseCase(JwtService jwtService, RefreshTokenService refreshTokenService,
      AppUserRepository userRepository) {
    this.jwtService = jwtService;
    this.refreshTokenService = refreshTokenService;
    this.userRepository = userRepository;
  }

  /**
   * noRollbackFor: when a reused token is detected we revoke all tokens of the user and then throw 401;
   * that revocation must not be rolled back together with the exception.
   */
  @Transactional(noRollbackFor = UnauthorizedException.class)
  public AuthRefreshResponse processRefresh(AuthRefreshRequest request) {
    String token = request.refreshToken();

    // 1) signature, expiry and token type
    Long userId = jwtService.verifyRefreshToken(token).orElseThrow(AuthRefreshUseCase::invalid);

    // 2) the token must be known to the server
    RefreshToken stored = refreshTokenService.find(token).orElseThrow(AuthRefreshUseCase::invalid);
    if (!stored.getUserId().equals(userId) || stored.getExpiresAt().isBefore(Instant.now())) {
      throw invalid();
    }

    // 3) an already used token means it may have been stolen: revoke the whole "family"
    if (stored.isRevoked()) {
      throw reuse(userId);
    }

    // 4) the user must still exist and have a confirmed e-mail (checked before the token is consumed)
    AppUser user = userRepository.findById(userId).orElseThrow(AuthRefreshUseCase::invalid);
    if (!user.isEmailVerified()) {
      throw new ForbiddenException("EMAIL_NOT_VERIFIED", "E-mail address is not confirmed yet");
    }
    if (!refreshTokenService.revokeIfActive(stored)) { // lost a race with a concurrent refresh
      throw reuse(userId);
    }

    // 5) rotation: new access token + new refresh token (the old one is revoked above)
    return new AuthRefreshResponse(
        jwtService.createAccessToken(user), "Bearer", jwtService.getAccessTtlSeconds(),
        refreshTokenService.issue(user), jwtService.getRefreshTtlSeconds());
  }

  private UnauthorizedException reuse(Long userId) {
    refreshTokenService.revokeAll(userId);
    log.warn("Refresh token reuse detected for userId={}, all refresh tokens were revoked", userId);
    return new UnauthorizedException("REFRESH_TOKEN_REUSED", "Refresh token was already used");
  }

  private static UnauthorizedException invalid() {
    return new UnauthorizedException("INVALID_REFRESH_TOKEN", "Refresh token is invalid or expired");
  }
}
