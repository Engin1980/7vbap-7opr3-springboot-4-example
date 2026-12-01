package cz.osu.prf.kip.springboot7opr3demo.api.auth.register;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.ConflictException;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;
import cz.osu.prf.kip.springboot7opr3demo.services.EmailVerificationService;
import cz.osu.prf.kip.springboot7opr3demo.services.PasswordService;

@Service
public class AuthRegisterUseCase {

  private final AppUserRepository repository;
  private final PasswordService passwordService;
  private final EmailVerificationService verificationService;

  public AuthRegisterUseCase(AppUserRepository repository, PasswordService passwordService,
      EmailVerificationService verificationService) {
    this.repository = repository;
    this.passwordService = passwordService;
    this.verificationService = verificationService;
  }

  @Transactional
  public AuthRegisterResponse processRegister(AuthRegisterRequest request) {
    passwordService.checkLength(request.password());
    String email = request.email().trim().toLowerCase(Locale.ROOT);
    if (repository.existsByEmail(email)) {
      throw new ConflictException("EMAIL_ALREADY_EXISTS", "User with this email already exists");
    }
    AppUser user = new AppUser();
    user.setEmail(email);
    user.setPasswordHash(passwordService.hash(request.password()));
    user.setRole(AppUserRole.USER);
    AppUser saved = repository.saveAndFlush(user);
    // Creates the confirmation token; the e-mail is sent after this transaction commits (and a failure
    // of the SMTP server never breaks the registration).
    verificationService.issueAndSend(saved);
    return AuthRegisterResponse.from(saved);
  }
}
