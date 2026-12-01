package cz.osu.prf.kip.springboot7opr3demo.api.auth.register;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.BadRequestException;
import cz.osu.prf.kip.springboot7opr3demo.common.error.ConflictException;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;

@Service
public class AuthRegisterUseCase {

  /** bcrypt only uses the first 72 bytes of the password. */
  private static final int BCRYPT_MAX_BYTES = 72;

  private final AppUserRepository repository;
  private final PasswordEncoder passwordEncoder;

  public AuthRegisterUseCase(AppUserRepository repository, PasswordEncoder passwordEncoder) {
    this.repository = repository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public AuthRegisterResponse processRegister(AuthRegisterRequest request) {
    if (request.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
      throw new BadRequestException("PASSWORD_TOO_LONG", "Password must not exceed 72 bytes");
    }
    String email = request.email().trim().toLowerCase(Locale.ROOT);
    if (repository.existsByEmail(email)) {
      throw new ConflictException("EMAIL_ALREADY_EXISTS", "User with this email already exists");
    }
    AppUser user = new AppUser();
    user.setEmail(email);
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setRole(AppUserRole.USER);
    return AuthRegisterResponse.from(repository.saveAndFlush(user));
  }
}
