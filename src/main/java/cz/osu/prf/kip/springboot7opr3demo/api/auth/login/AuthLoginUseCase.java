package cz.osu.prf.kip.springboot7opr3demo.api.auth.login;

import java.util.Locale;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.ForbiddenException;
import cz.osu.prf.kip.springboot7opr3demo.common.error.UnauthorizedException;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.services.JwtService;
import cz.osu.prf.kip.springboot7opr3demo.services.RefreshTokenService;

@Service
public class AuthLoginUseCase {

  private final AppUserRepository repository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final RefreshTokenService refreshTokenService;
  /** Compared against when the user does not exist, so both failure paths take similar time. */
  private final String dummyHash;

  public AuthLoginUseCase(AppUserRepository repository, PasswordEncoder passwordEncoder, JwtService jwtService,
      RefreshTokenService refreshTokenService) {
    this.repository = repository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.refreshTokenService = refreshTokenService;
    this.dummyHash = passwordEncoder.encode("dummy-password-for-timing");
  }

  @Transactional
  public AuthLoginResponse processLogin(AuthLoginRequest request) {
    String email = request.email().trim().toLowerCase(Locale.ROOT);
    Optional<AppUser> found = repository.findByEmail(email);

    String hash = found.map(AppUser::getPasswordHash).filter(h -> !h.isEmpty()).orElse(dummyHash);
    boolean passwordOk = passwordEncoder.matches(request.password(), hash);

    if (found.isEmpty() || !passwordOk || found.get().getPasswordHash().isEmpty()) {
      // Same answer for unknown e-mail, wrong password and users without a password.
      throw new UnauthorizedException("INVALID_CREDENTIALS", "Invalid e-mail or password");
    }
    AppUser user = found.get();
    // Checked only after the password is known to be correct, so it cannot be used to probe which e-mails exist.
    if (!user.isEmailVerified()) {
      throw new ForbiddenException("EMAIL_NOT_VERIFIED",
          "E-mail address is not confirmed yet, open the link in the confirmation e-mail");
    }
    return AuthLoginResponse.of(
        jwtService.createAccessToken(user), jwtService.getAccessTtlSeconds(),
        refreshTokenService.issue(user), jwtService.getRefreshTtlSeconds(),
        user);
  }
}
