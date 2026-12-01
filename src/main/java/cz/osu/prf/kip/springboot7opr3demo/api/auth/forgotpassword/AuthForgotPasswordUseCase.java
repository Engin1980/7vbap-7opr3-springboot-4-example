package cz.osu.prf.kip.springboot7opr3demo.api.auth.forgotpassword;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.services.PasswordResetService;

@Service
public class AuthForgotPasswordUseCase {

  private final AppUserRepository userRepository;
  private final PasswordResetService passwordResetService;

  public AuthForgotPasswordUseCase(AppUserRepository userRepository, PasswordResetService passwordResetService) {
    this.userRepository = userRepository;
    this.passwordResetService = passwordResetService;
  }

  /**
   * Always answers the same, whether the address exists, is not confirmed or was asked for too recently.
   * An e-mail is issued only for an existing user with a confirmed e-mail and at most once per interval.
   * (An account created by an administrator without a password is confirmed, so it can set its first
   * password this way.)
   */
  @Transactional
  public AuthForgotPasswordResponse processForgotPassword(AuthForgotPasswordRequest request) {
    String email = request.email().trim().toLowerCase(Locale.ROOT);
    userRepository.findByEmail(email)
        .filter(user -> user.isEmailVerified())
        .filter(user -> passwordResetService.canRequest(user.getId()))
        .ifPresent(passwordResetService::issueAndSend);
    return AuthForgotPasswordResponse.accepted();
  }
}
