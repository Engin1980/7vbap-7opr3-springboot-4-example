package cz.osu.prf.kip.springboot7opr3demo.model;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

  boolean existsByEmail(String email);

  Optional<AppUser> findByEmail(String email);

  /**
   * Paged search by e-mail ("contains", case-insensitive). The pattern must already contain
   * the wildcards and escape special characters with '!'. Sorting comes from the Pageable.
   */
  @Query(value = "select u from AppUser u where lower(u.email) like :pattern escape '!'",
      countQuery = "select count(u) from AppUser u where lower(u.email) like :pattern escape '!'")
  Page<AppUser> search(@Param("pattern") String pattern, Pageable pageable);
}
