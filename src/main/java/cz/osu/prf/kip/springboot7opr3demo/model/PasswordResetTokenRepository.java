package cz.osu.prf.kip.springboot7opr3demo.model;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

  Optional<PasswordResetToken> findByTokenHash(String tokenHash);

  /** Newest token of the user, used for the request rate limit. */
  Optional<PasswordResetToken> findFirstByUserIdOrderByCreatedAtDesc(Long userId);

  /**
   * Marks the token as used in one atomic UPDATE. Returns 0 when somebody used it first, so two parallel
   * resets with the same token cannot both succeed.
   */
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update PasswordResetToken t set t.usedAt = :now where t.id = :id and t.usedAt is null")
  int markUsed(@Param("id") Long id, @Param("now") Instant now);

  /** Invalidates the links from earlier e-mails (a new one is issued, or the password was reset). */
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("delete from PasswordResetToken t where t.userId = :userId and t.usedAt is null")
  int deleteUnusedByUserId(@Param("userId") Long userId);

  /** Housekeeping of expired, unused tokens. */
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("delete from PasswordResetToken t where t.usedAt is null and t.expiresAt < :now")
  int deleteExpired(@Param("now") Instant now);
}
