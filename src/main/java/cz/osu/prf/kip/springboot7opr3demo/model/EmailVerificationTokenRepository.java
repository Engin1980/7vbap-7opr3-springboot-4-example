package cz.osu.prf.kip.springboot7opr3demo.model;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {

  Optional<EmailVerificationToken> findByTokenHash(String tokenHash);

  /** Newest token of the user, used for the resend rate limit. */
  Optional<EmailVerificationToken> findFirstByUserIdOrderByCreatedAtDesc(Long userId);

  /** Invalidates the links from earlier e-mails when a new one is issued. */
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("delete from EmailVerificationToken t where t.userId = :userId and t.usedAt is null")
  int deleteUnusedByUserId(@Param("userId") Long userId);

  /** Housekeeping of expired, unused tokens. */
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("delete from EmailVerificationToken t where t.usedAt is null and t.expiresAt < :now")
  int deleteExpired(@Param("now") Instant now);
}
