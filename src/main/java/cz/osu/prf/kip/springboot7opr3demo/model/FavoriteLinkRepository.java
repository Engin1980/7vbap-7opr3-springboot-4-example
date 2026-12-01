package cz.osu.prf.kip.springboot7opr3demo.model;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FavoriteLinkRepository extends JpaRepository<FavoriteLink, Long> {

  /** The pattern comes from SearchPattern (lower-case, wildcards, '!' escape). Matches title OR url. */
  @Query(value = "select l from FavoriteLink l where l.userId = :userId "
      + "and (lower(l.title) like :pattern escape '!' or lower(l.url) like :pattern escape '!')",
      countQuery = "select count(l) from FavoriteLink l where l.userId = :userId "
          + "and (lower(l.title) like :pattern escape '!' or lower(l.url) like :pattern escape '!')")
  Page<FavoriteLink> searchByUser(@Param("userId") Long userId, @Param("pattern") String pattern, Pageable pageable);

  @Query(value = "select l from FavoriteLink l "
      + "where (lower(l.title) like :pattern escape '!' or lower(l.url) like :pattern escape '!')",
      countQuery = "select count(l) from FavoriteLink l "
          + "where (lower(l.title) like :pattern escape '!' or lower(l.url) like :pattern escape '!')")
  Page<FavoriteLink> searchAll(@Param("pattern") String pattern, Pageable pageable);

  Optional<FavoriteLink> findByIdAndUserId(Long id, Long userId);

  boolean existsByUserIdAndUrlHash(Long userId, String urlHash);

  boolean existsByUserIdAndUrlHashAndIdNot(Long userId, String urlHash, Long id);

  @Modifying
  @Query("delete from FavoriteLink l where l.id = :id and l.userId = :userId")
  int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

  /** Single atomic UPDATE (no read-modify-write), so concurrent opens are never lost. */
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update FavoriteLink l set l.clickCount = l.clickCount + 1 where l.id = :id and l.userId = :userId")
  int incrementClickCount(@Param("id") Long id, @Param("userId") Long userId);
}
