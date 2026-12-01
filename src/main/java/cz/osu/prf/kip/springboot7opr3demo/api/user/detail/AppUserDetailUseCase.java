package cz.osu.prf.kip.springboot7opr3demo.api.user.detail;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.NotFoundException;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;

@Service
public class AppUserDetailUseCase {

  private final AppUserRepository repository;

  public AppUserDetailUseCase(AppUserRepository repository) {
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public AppUserDetailResponse processDetail(Long userId) {
    return repository.findById(userId)
        .map(AppUserDetailResponse::from)
        .orElseThrow(() -> new NotFoundException("USER_NOT_FOUND", "User not found"));
  }
}
