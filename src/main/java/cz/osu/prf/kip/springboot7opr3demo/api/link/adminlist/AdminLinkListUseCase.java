package cz.osu.prf.kip.springboot7opr3demo.api.link.adminlist;

import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.paging.PageResponse;
import cz.osu.prf.kip.springboot7opr3demo.common.paging.SearchPattern;
import cz.osu.prf.kip.springboot7opr3demo.common.paging.SortParser;
import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLinkRepository;

@Service
public class AdminLinkListUseCase {

  private static final Map<String, String> SORTABLE = Map.of(
      "id", "id", "title", "title", "url", "url", "clickcount", "clickCount", "createdat", "createdAt");
  private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id"));

  private final FavoriteLinkRepository repository;

  public AdminLinkListUseCase(FavoriteLinkRepository repository) {
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public PageResponse<AdminLinkListResponse> processList(AdminLinkListRequest request) {
    Pageable pageable = PageRequest.of(request.pageOrDefault(), request.sizeOrDefault(),
        SortParser.parse(request.sort(), SORTABLE, DEFAULT_SORT));
    return PageResponse.from(repository.searchAll(SearchPattern.contains(request.query()), pageable),
        AdminLinkListResponse::from);
  }
}
