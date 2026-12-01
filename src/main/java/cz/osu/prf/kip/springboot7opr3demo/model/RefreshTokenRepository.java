package cz.osu.prf.kip.springboot7opr3demo.model;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

  Optional<RefreshToken> findByTokenHash(String tokenHash);

  /** Atomically revokes one token. Returns 0 when it was already revoked (e.g. a concurrent refresh). */
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update RefreshToken t set t.revoked = true where t.id = :id and t.revoked = false")
  int revokeIfActive(@Param("id") Long id);

  /** Revokes every active token of the user (used when token reuse is detected). */
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update RefreshToken t set t.revoked = true where t.userId = :userId and t.revoked = false")
  int revokeAllByUserId(@Param("userId") Long userId);

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("delete from RefreshToken t where t.userId = :userId and t.expiresAt < :now")
  int deleteExpiredByUserId(@Param("userId") Long userId, @Param("now") Instant now);
}
