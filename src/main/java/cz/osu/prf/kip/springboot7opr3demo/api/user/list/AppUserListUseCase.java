package cz.osu.prf.kip.springboot7opr3demo.api.user.list;

import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.paging.PageResponse;
import cz.osu.prf.kip.springboot7opr3demo.common.paging.SearchPattern;
import cz.osu.prf.kip.springboot7opr3demo.common.paging.SortParser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;

@Service
public class AppUserListUseCase {

  private static final Map<String, String> SORTABLE = Map.of(
      "id", "id", "email", "email", "role", "role", "createdat", "createdAt");

  private final AppUserRepository repository;

  public AppUserListUseCase(AppUserRepository repository) {
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public PageResponse<AppUserListResponse> processList(AppUserListRequest request) {
    Sort sort = SortParser.parse(request.sort(), SORTABLE, Sort.by(Sort.Order.asc("id")));
    Pageable pageable = PageRequest.of(request.pageOrDefault(), request.sizeOrDefault(), sort);
    return PageResponse.from(repository.search(SearchPattern.contains(request.query()), pageable),
        AppUserListResponse::from);
  }
}
