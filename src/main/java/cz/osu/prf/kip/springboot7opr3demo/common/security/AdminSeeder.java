package cz.osu.prf.kip.springboot7opr3demo.common.security;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;

/** Creates the first administrator from ADMIN_EMAIL / ADMIN_PASSWORD if it does not exist yet. */
@Component
public class AdminSeeder implements ApplicationRunner {

  private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

  private final AppUserRepository repository;
  private final PasswordEncoder passwordEncoder;
  private final String email;
  private final String password;

  public AdminSeeder(AppUserRepository repository, PasswordEncoder passwordEncoder,
      @Value("${app.admin.email:}") String email, @Value("${app.admin.password:}") String password) {
    this.repository = repository;
    this.passwordEncoder = passwordEncoder;
    this.email = email;
    this.password = password;
  }

  @Override
  public void run(ApplicationArguments args) {
    seed();
    if (repository.countByRole(AppUserRole.ADMIN) == 0) {
      log.warn("No administrator exists in the database. Set ADMIN_EMAIL and ADMIN_PASSWORD and restart, "
          + "otherwise nobody can use the /api/admin endpoints. The system must always have at least one administrator.");
    }
  }

  private void seed() {
    if (email.isBlank() || password.isBlank()) {
      log.info("Admin seed skipped: ADMIN_EMAIL / ADMIN_PASSWORD are not set");
      return;
    }
    String normalized = email.trim().toLowerCase(Locale.ROOT);
    if (repository.existsByEmail(normalized)) {
      log.info("Admin seed skipped: user with ADMIN_EMAIL already exists");
      return;
    }
    AppUser admin = new AppUser();
    admin.setEmail(normalized);
    admin.setPasswordHash(passwordEncoder.encode(password));
    admin.setRole(AppUserRole.ADMIN);
    admin.setEmailVerified(true);
    repository.save(admin);
    log.warn("Administrator account was created from ADMIN_EMAIL / ADMIN_PASSWORD in the configuration. "
        + "Change its password after the first login. The system must always have at least one administrator. "
        + "If this seeded administrator is deleted, it is created again on the next startup.");
  }
}
