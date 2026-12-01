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
import cz.osu.prf.kip.springboot7opr3demo.model.EmailVerificationToken;
import cz.osu.prf.kip.springboot7opr3demo.model.EmailVerificationTokenRepository;

/** Creates verification tokens (stored as hashes) and triggers the e-mail with the link. */
@Service
public class EmailVerificationService {

  private final EmailVerificationTokenRepository repository;
  private final ApplicationEventPublisher events;
  private final SecureRandom random = new SecureRandom();
  private final Duration ttl;
  private final Duration resendInterval;

  public EmailVerificationService(EmailVerificationTokenRepository repository, ApplicationEventPublisher events,
      @Value("${app.email-verification.ttl-hours}") long ttlHours,
      @Value("${app.email-verification.resend-interval-seconds}") long resendIntervalSeconds) {
    this.repository = repository;
    this.events = events;
    this.ttl = Duration.ofHours(ttlHours);
    this.resendInterval = Duration.ofSeconds(resendIntervalSeconds);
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

    EmailVerificationToken entity = new EmailVerificationToken();
    entity.setUserId(user.getId());
    entity.setTokenHash(TokenHasher.sha256Hex(token));
    entity.setExpiresAt(now.plus(ttl));
    repository.save(entity);

    events.publishEvent(new VerificationEmailEvent(user.getId(), user.getEmail(), token));
  }

  /** False when an e-mail was already issued to the user less than the resend interval ago. */
  @Transactional(readOnly = true)
  public boolean canResend(Long userId) {
    return repository.findFirstByUserIdOrderByCreatedAtDesc(userId)
        .map(last -> last.getCreatedAt().plus(resendInterval).isBefore(Instant.now()))
        .orElse(true);
  }
}
