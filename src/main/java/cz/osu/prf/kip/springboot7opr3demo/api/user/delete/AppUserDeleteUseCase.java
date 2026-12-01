package cz.osu.prf.kip.springboot7opr3demo.api.user.delete;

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

@Service
public class AppUserDeleteUseCase {

  private static final Logger log = LoggerFactory.getLogger(AppUserDeleteUseCase.class);

  private final AppUserRepository repository;

  public AppUserDeleteUseCase(AppUserRepository repository) {
    this.repository = repository;
  }

  @Transactional
  public void processDelete(Long actorId, Long targetId) {
    if (actorId.equals(targetId)) {
      throw new ConflictException("CANNOT_DELETE_SELF", "Administrators cannot delete themselves here");
    }
    // Locks the admin rows: concurrent removals of admins are serialized, so the last-admin check is reliable.
    List<AppUser> admins = repository.findAllByRole(AppUserRole.ADMIN);
    AppUser target = repository.findById(targetId)
        .orElseThrow(() -> new NotFoundException("USER_NOT_FOUND", "User not found"));
    if (target.getRole() == AppUserRole.ADMIN && admins.size() <= 1) {
      throw new ConflictException("LAST_ADMIN_REQUIRED", "The last administrator cannot be deleted");
    }
    repository.delete(target);
    log.info("User id={} was deleted by administrator id={}", targetId, actorId);
  }
}
