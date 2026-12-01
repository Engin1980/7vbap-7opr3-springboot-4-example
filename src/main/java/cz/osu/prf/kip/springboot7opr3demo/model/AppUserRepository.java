package cz.osu.prf.kip.springboot7opr3demo.model;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

  boolean existsByEmail(String email);

  List<AppUser> findAllByOrderByIdAsc();
}
