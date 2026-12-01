package cz.osu.prf.kip.springboot7opr3demo.services;

import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.RefreshToken;
import cz.osu.prf.kip.springboot7opr3demo.model.RefreshTokenRepository;

/** Stores refresh tokens (as hashes) and offers the primitives for rotation and revocation. */
@Service
public class RefreshTokenService {

  private final RefreshTokenRepository repository;
  private final JwtService jwtService;

  public RefreshTokenService(RefreshTokenRepository repository, JwtService jwtService) {
    this.repository = repository;
    this.jwtService = jwtService;
  }

  /** Creates a new refresh token for the user, stores its hash and returns the token itself. */
  @Transactional
  public String issue(AppUser user) {
    repository.deleteExpiredByUserId(user.getId(), Instant.now()); // housekeeping
    JwtService.IssuedRefreshToken issued = jwtService.createRefreshToken(user);
    RefreshToken entity = new RefreshToken();
    entity.setUserId(user.getId());
    entity.setTokenHash(hash(issued.token()));
    entity.setExpiresAt(issued.expiresAt());
    repository.save(entity);
    return issued.token();
  }

  @Transactional(readOnly = true)
  public Optional<RefreshToken> find(String token) {
    return repository.findByTokenHash(hash(token));
  }

  /** Marks the token as used. False means it was already revoked (reuse or a concurrent refresh). */
  @Transactional
  public boolean revokeIfActive(RefreshToken token) {
    return repository.revokeIfActive(token.getId()) == 1;
  }

  @Transactional
  public void revokeAll(Long userId) {
    repository.revokeAllByUserId(userId);
  }

  static String hash(String token) {
    return TokenHasher.sha256Hex(token);
  }
}
