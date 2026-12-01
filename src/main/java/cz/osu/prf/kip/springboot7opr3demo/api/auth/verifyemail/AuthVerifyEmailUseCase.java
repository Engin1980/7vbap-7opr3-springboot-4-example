package cz.osu.prf.kip.springboot7opr3demo.api.auth.verifyemail;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.BadRequestException;
import cz.osu.prf.kip.springboot7opr3demo.common.error.GoneException;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.model.EmailVerificationToken;
import cz.osu.prf.kip.springboot7opr3demo.model.EmailVerificationTokenRepository;
import cz.osu.prf.kip.springboot7opr3demo.services.TokenHasher;

/** Shared by POST /api/auth/verify-email (JSON body) and GET /api/auth/verify-email?token= (link in the e-mail). */
@Service
public class AuthVerifyEmailUseCase {

  private static final Logger log = LoggerFactory.getLogger(AuthVerifyEmailUseCase.class);

  private final EmailVerificationTokenRepository tokenRepository;
  private final AppUserRepository userRepository;

  public AuthVerifyEmailUseCase(EmailVerificationTokenRepository tokenRepository, AppUserRepository userRepository) {
    this.tokenRepository = tokenRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public AuthVerifyEmailResponse processVerify(String token) {
    if (token == null || token.isBlank()) {
      throw invalid();
    }
    EmailVerificationToken stored = tokenRepository.findByTokenHash(TokenHasher.sha256Hex(token.trim()))
        .orElseThrow(AuthVerifyEmailUseCase::invalid);
    AppUser user = userRepository.findById(stored.getUserId()).orElseThrow(AuthVerifyEmailUseCase::invalid);

    if (user.isEmailVerified()) {
      return new AuthVerifyEmailResponse(true, true, "E-mail address was already confirmed");
    }
    if (stored.getUsedAt() != null) {
      throw invalid();
    }
    Instant now = Instant.now();
    if (stored.getExpiresAt().isBefore(now)) {
      throw new GoneException("VERIFICATION_TOKEN_EXPIRED",
          "The confirmation link has expired, request a new one (resend-verification)");
    }
    stored.setUsedAt(now);
    user.setEmailVerified(true);
    log.info("E-mail of user id={} was confirmed", user.getId());
    return new AuthVerifyEmailResponse(true, false, "E-mail address was confirmed, you can log in now");
  }

  private static BadRequestException invalid() {
    return new BadRequestException("INVALID_VERIFICATION_TOKEN", "The confirmation token is invalid");
  }
}
