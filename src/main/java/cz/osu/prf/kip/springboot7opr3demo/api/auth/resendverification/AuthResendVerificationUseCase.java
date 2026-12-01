package cz.osu.prf.kip.springboot7opr3demo.api.auth.resendverification;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.services.EmailVerificationService;

@Service
public class AuthResendVerificationUseCase {

  private final AppUserRepository userRepository;
  private final EmailVerificationService verificationService;

  public AuthResendVerificationUseCase(AppUserRepository userRepository, EmailVerificationService verificationService) {
    this.userRepository = userRepository;
    this.verificationService = verificationService;
  }

  /**
   * Always answers the same, whether the address exists, is already confirmed or was asked for too recently.
   * A new e-mail is issued only for an existing, unconfirmed user and at most once per interval.
   */
  @Transactional
  public AuthResendVerificationResponse processResend(AuthResendVerificationRequest request) {
    String email = request.email().trim().toLowerCase(Locale.ROOT);
    userRepository.findByEmail(email)
        .filter(user -> !user.isEmailVerified())
        .filter(user -> verificationService.canResend(user.getId()))
        .ifPresent(verificationService::issueAndSend);
    return AuthResendVerificationResponse.accepted();
  }
}
