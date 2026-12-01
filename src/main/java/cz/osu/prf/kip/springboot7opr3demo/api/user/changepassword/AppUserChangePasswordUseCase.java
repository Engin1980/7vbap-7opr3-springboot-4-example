package cz.osu.prf.kip.springboot7opr3demo.api.user.changepassword;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.BadRequestException;
import cz.osu.prf.kip.springboot7opr3demo.common.error.UnauthorizedException;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.services.PasswordService;
import cz.osu.prf.kip.springboot7opr3demo.services.RefreshTokenService;

@Service
public class AppUserChangePasswordUseCase {

  private static final Logger log = LoggerFactory.getLogger(AppUserChangePasswordUseCase.class);

  private final AppUserRepository repository;
  private final PasswordService passwordService;
  private final RefreshTokenService refreshTokenService;

  public AppUserChangePasswordUseCase(AppUserRepository repository, PasswordService passwordService,
      RefreshTokenService refreshTokenService) {
    this.repository = repository;
    this.passwordService = passwordService;
    this.refreshTokenService = refreshTokenService;
  }

  @Transactional
  public void processChangePassword(Long userId, AppUserChangePasswordRequest request) {
    // The access token of a deleted user is valid until it expires, so the user may be gone.
    AppUser user = repository.findById(userId)
        .orElseThrow(() -> new UnauthorizedException("UNAUTHORIZED", "User no longer exists"));
    if (!passwordService.matches(request.currentPassword(), user.getPasswordHash())) {
      throw new UnauthorizedException("INVALID_CREDENTIALS", "Current password is not correct");
    }
    if (request.newPassword().equals(request.currentPassword())) {
      throw new BadRequestException("PASSWORD_UNCHANGED", "New password must differ from the current one");
    }
    user.setPasswordHash(passwordService.hash(request.newPassword()));
    // Sessions on other devices must log in again with the new password.
    refreshTokenService.revokeAll(userId);
    log.info("User id={} changed the password", userId);
  }
}
