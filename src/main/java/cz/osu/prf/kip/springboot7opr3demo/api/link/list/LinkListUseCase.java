package cz.osu.prf.kip.springboot7opr3demo.api.link.list;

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
public class LinkListUseCase {

  private static final Map<String, String> SORTABLE = Map.of(
      "id", "id", "title", "title", "url", "url", "clickcount", "clickCount", "createdat", "createdAt");
  private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id"));

  private final FavoriteLinkRepository repository;

  public LinkListUseCase(FavoriteLinkRepository repository) {
    this.repository = repository;
  }

  /** Only the links of the given (authenticated) user are ever returned. */
  @Transactional(readOnly = true)
  public PageResponse<LinkListResponse> processList(Long userId, LinkListRequest request) {
    Pageable pageable = PageRequest.of(request.pageOrDefault(), request.sizeOrDefault(),
        SortParser.parse(request.sort(), SORTABLE, DEFAULT_SORT));
    return PageResponse.from(
        repository.searchByUser(userId, SearchPattern.contains(request.query()), pageable),
        LinkListResponse::from);
  }
}
