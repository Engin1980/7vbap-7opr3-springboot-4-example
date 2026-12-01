package cz.osu.prf.kip.springboot7opr3demo.api.user.list;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;

@Service
public class AppUserListUseCase {

  private final AppUserRepository repository;

  public AppUserListUseCase(AppUserRepository repository) {
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public List<AppUserListResponse> processList() {
    return repository.findAllByOrderByIdAsc().stream().map(AppUserListResponse::from).toList();
  }
}
