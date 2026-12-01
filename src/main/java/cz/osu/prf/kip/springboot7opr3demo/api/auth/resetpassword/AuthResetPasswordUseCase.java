package cz.osu.prf.kip.springboot7opr3demo.api.auth.resetpassword;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.BadRequestException;
import cz.osu.prf.kip.springboot7opr3demo.common.error.GoneException;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.model.PasswordResetToken;
import cz.osu.prf.kip.springboot7opr3demo.model.PasswordResetTokenRepository;
import cz.osu.prf.kip.springboot7opr3demo.services.PasswordService;
import cz.osu.prf.kip.springboot7opr3demo.services.RefreshTokenService;
import cz.osu.prf.kip.springboot7opr3demo.services.TokenHasher;

@Service
public class AuthResetPasswordUseCase {

  private static final Logger log = LoggerFactory.getLogger(AuthResetPasswordUseCase.class);

  private final PasswordResetTokenRepository tokenRepository;
  private final AppUserRepository userRepository;
  private final PasswordService passwordService;
  private final RefreshTokenService refreshTokenService;

  public AuthResetPasswordUseCase(PasswordResetTokenRepository tokenRepository, AppUserRepository userRepository,
      PasswordService passwordService, RefreshTokenService refreshTokenService) {
    this.tokenRepository = tokenRepository;
    this.userRepository = userRepository;
    this.passwordService = passwordService;
    this.refreshTokenService = refreshTokenService;
  }

  @Transactional
  public void processResetPassword(AuthResetPasswordRequest request) {
    passwordService.checkLength(request.newPassword());

    PasswordResetToken stored = tokenRepository.findByTokenHash(TokenHasher.sha256Hex(request.token().trim()))
        .orElseThrow(AuthResetPasswordUseCase::invalid);
    if (stored.getUsedAt() != null) {
      throw invalid();
    }
    Instant now = Instant.now();
    if (stored.getExpiresAt().isBefore(now)) {
      throw new GoneException("RESET_TOKEN_EXPIRED", "The link has expired, ask for a new one (forgot-password)");
    }
    // One atomic UPDATE: of two parallel requests with the same token only one can win.
    if (tokenRepository.markUsed(stored.getId(), now) == 0) {
      throw invalid();
    }

    Long userId = stored.getUserId();
    AppUser user = userRepository.findById(userId).orElseThrow(AuthResetPasswordUseCase::invalid);
    user.setPasswordHash(passwordService.hash(request.newPassword()));
    tokenRepository.deleteUnusedByUserId(userId); // other links from earlier e-mails stop working
    refreshTokenService.revokeAll(userId); // every session has to log in again with the new password
    log.info("Password of user id={} was reset", userId);
  }

  private static BadRequestException invalid() {
    return new BadRequestException("INVALID_RESET_TOKEN", "The reset token is invalid or was already used");
  }
}
