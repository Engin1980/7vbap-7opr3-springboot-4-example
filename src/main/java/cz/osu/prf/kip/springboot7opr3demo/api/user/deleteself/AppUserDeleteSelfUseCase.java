package cz.osu.prf.kip.springboot7opr3demo.api.user.deleteself;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.ConflictException;
import cz.osu.prf.kip.springboot7opr3demo.common.error.UnauthorizedException;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;
import cz.osu.prf.kip.springboot7opr3demo.services.PasswordService;

@Service
public class AppUserDeleteSelfUseCase {

  private static final Logger log = LoggerFactory.getLogger(AppUserDeleteSelfUseCase.class);

  private final AppUserRepository repository;
  private final PasswordService passwordService;

  public AppUserDeleteSelfUseCase(AppUserRepository repository, PasswordService passwordService) {
    this.repository = repository;
    this.passwordService = passwordService;
  }

  /** The links and refresh tokens of the user are removed by the database (ON DELETE CASCADE). */
  @Transactional
  public void processDeleteSelf(Long userId, AppUserDeleteSelfRequest request) {
    AppUser user = repository.findById(userId)
        .orElseThrow(() -> new UnauthorizedException("UNAUTHORIZED", "User no longer exists"));
    if (!passwordService.matches(request.password(), user.getPasswordHash())) {
      throw new UnauthorizedException("INVALID_CREDENTIALS", "Password is not correct");
    }
    if (user.getRole() == AppUserRole.ADMIN) {
      throw new ConflictException("ADMIN_CANNOT_DELETE_SELF",
          "An administrator cannot delete their own account, another administrator has to do it");
    }
    repository.delete(user);
    log.info("User id={} deleted their own account", userId);
  }
}
