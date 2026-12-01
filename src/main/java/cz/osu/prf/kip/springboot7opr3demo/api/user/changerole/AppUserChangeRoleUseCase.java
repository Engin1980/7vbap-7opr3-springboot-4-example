package cz.osu.prf.kip.springboot7opr3demo.api.user.changerole;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.ConflictException;
import cz.osu.prf.kip.springboot7opr3demo.common.error.NotFoundException;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;
import cz.osu.prf.kip.springboot7opr3demo.services.RefreshTokenService;

@Service
public class AppUserChangeRoleUseCase {

  private static final Logger log = LoggerFactory.getLogger(AppUserChangeRoleUseCase.class);

  private final AppUserRepository repository;
  private final RefreshTokenService refreshTokenService;

  public AppUserChangeRoleUseCase(AppUserRepository repository, RefreshTokenService refreshTokenService) {
    this.repository = repository;
    this.refreshTokenService = refreshTokenService;
  }

  @Transactional
  public AppUserChangeRoleResponse processChangeRole(Long actorId, Long targetId, AppUserChangeRoleRequest request) {
    if (actorId.equals(targetId)) {
      throw new ConflictException("CANNOT_CHANGE_OWN_ROLE", "Administrators cannot change their own role");
    }
    // Locks the admin rows: concurrent removals of admins are serialized, so the last-admin check is reliable.
    List<AppUser> admins = repository.findAllByRole(AppUserRole.ADMIN);
    AppUser target = repository.findById(targetId)
        .orElseThrow(() -> new NotFoundException("USER_NOT_FOUND", "User not found"));

    if (target.getRole() == request.role()) {
      return AppUserChangeRoleResponse.from(target); // nothing to change, idempotent
    }
    if (target.getRole() == AppUserRole.ADMIN && admins.size() <= 1) {
      throw new ConflictException("LAST_ADMIN_REQUIRED", "The role of the last administrator cannot be removed");
    }
    target.setRole(request.role());
    // The new role is taken from the database when the next access token is issued, so force a fresh login.
    refreshTokenService.revokeAll(targetId);
    log.info("Role of user id={} was changed to {} by administrator id={}", targetId, request.role(), actorId);
    return AppUserChangeRoleResponse.from(target);
  }
}
