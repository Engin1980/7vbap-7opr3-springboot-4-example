package cz.osu.prf.kip.springboot7opr3demo.model;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

  boolean existsByEmail(String email);

  Optional<AppUser> findByEmail(String email);

  long countByRole(AppUserRole role);

  /**
   * Loads all users with the given role with SELECT ... FOR UPDATE. Used before removing an admin (delete or
   * demotion): concurrent transactions queue up here, so the "at least one admin" check cannot be raced.
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  List<AppUser> findAllByRole(AppUserRole role);

  /**
   * Paged search by e-mail ("contains", case-insensitive). The pattern must already contain
   * the wildcards and escape special characters with '!'. Sorting comes from the Pageable.
   */
  @Query(value = "select u from AppUser u where lower(u.email) like :pattern escape '!'",
      countQuery = "select count(u) from AppUser u where lower(u.email) like :pattern escape '!'")
  Page<AppUser> search(@Param("pattern") String pattern, Pageable pageable);
}
