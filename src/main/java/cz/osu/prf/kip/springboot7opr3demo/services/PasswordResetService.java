package cz.osu.prf.kip.springboot7opr3demo.services;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.PasswordResetToken;
import cz.osu.prf.kip.springboot7opr3demo.model.PasswordResetTokenRepository;

/** Creates password recovery tokens (stored as hashes) and triggers the e-mail with the link. */
@Service
public class PasswordResetService {

  private final PasswordResetTokenRepository repository;
  private final ApplicationEventPublisher events;
  private final SecureRandom random = new SecureRandom();
  private final Duration ttl;
  private final Duration requestInterval;

  public PasswordResetService(PasswordResetTokenRepository repository, ApplicationEventPublisher events,
      @Value("${app.password-reset.ttl-minutes}") long ttlMinutes,
      @Value("${app.password-reset.resend-interval-seconds}") long requestIntervalSeconds) {
    this.repository = repository;
    this.events = events;
    this.ttl = Duration.ofMinutes(ttlMinutes);
    this.requestInterval = Duration.ofSeconds(requestIntervalSeconds);
  }

  /**
   * Invalidates the unused tokens of the user, creates a new one and publishes the event that sends the
   * e-mail after the surrounding transaction commits. Must be called inside a transaction.
   */
  @Transactional
  public void issueAndSend(AppUser user) {
    Instant now = Instant.now();
    repository.deleteExpired(now); // housekeeping
    repository.deleteUnusedByUserId(user.getId());

    byte[] bytes = new byte[32]; // 256 bits of randomness
    random.nextBytes(bytes);
    String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

    PasswordResetToken entity = new PasswordResetToken();
    entity.setUserId(user.getId());
    entity.setTokenHash(TokenHasher.sha256Hex(token));
    entity.setExpiresAt(now.plus(ttl));
    repository.save(entity);

    events.publishEvent(new PasswordResetEmailEvent(user.getId(), user.getEmail(), token));
  }

  /** False when an e-mail was already issued to the user less than the request interval ago. */
  @Transactional(readOnly = true)
  public boolean canRequest(Long userId) {
    return repository.findFirstByUserIdOrderByCreatedAtDesc(userId)
        .map(last -> last.getCreatedAt().plus(requestInterval).isBefore(Instant.now()))
        .orElse(true);
  }
}
