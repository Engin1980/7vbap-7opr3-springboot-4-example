package cz.osu.prf.kip.springboot7opr3demo.api.user.create;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.ConflictException;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;

@Service
public class AppUserCreateUseCase {

  private final AppUserRepository repository;

  public AppUserCreateUseCase(AppUserRepository repository) {
    this.repository = repository;
  }

  @Transactional
  public AppUserCreateResponse processCreate(AppUserCreateRequest request) {
    String email = request.email().trim().toLowerCase(Locale.ROOT);
    if (repository.existsByEmail(email)) {
      throw new ConflictException("EMAIL_ALREADY_EXISTS", "User with this email already exists");
    }
    AppUser user = new AppUser();
    user.setEmail(email);
    user.setEmailVerified(true); // created by an administrator, no e-mail confirmation
    // Step 3: password hash is intentionally left empty (bcrypt arrives in step 5).
    return AppUserCreateResponse.from(repository.saveAndFlush(user));
  }
}
