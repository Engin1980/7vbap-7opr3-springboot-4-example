package cz.osu.prf.kip.springboot7opr3demo.services;

import java.nio.charset.StandardCharsets;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import cz.osu.prf.kip.springboot7opr3demo.common.error.BadRequestException;

/** Hashing and checking of passwords (bcrypt). */
@Service
public class PasswordService {

  /** bcrypt only uses the first 72 bytes of the password. */
  private static final int BCRYPT_MAX_BYTES = 72;

  private final PasswordEncoder passwordEncoder;

  public PasswordService(PasswordEncoder passwordEncoder) {
    this.passwordEncoder = passwordEncoder;
  }

  /** Rejects passwords that bcrypt would silently truncate (multi-byte characters count as several bytes). */
  public void checkLength(String rawPassword) {
    if (rawPassword.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
      throw new BadRequestException("PASSWORD_TOO_LONG", "Password must not exceed 72 bytes");
    }
  }

  public String hash(String rawPassword) {
    checkLength(rawPassword);
    return passwordEncoder.encode(rawPassword);
  }

  /** False for users without a password (empty hash), e.g. those created by an admin. */
  public boolean matches(String rawPassword, String hash) {
    return hash != null && !hash.isEmpty() && passwordEncoder.matches(rawPassword, hash);
  }
}
