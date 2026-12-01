package cz.osu.prf.kip.springboot7opr3demo.api.link.adminuserlist;

import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.NotFoundException;
import cz.osu.prf.kip.springboot7opr3demo.common.paging.PageResponse;
import cz.osu.prf.kip.springboot7opr3demo.common.paging.SearchPattern;
import cz.osu.prf.kip.springboot7opr3demo.common.paging.SortParser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLinkRepository;

@Service
public class AdminUserLinkListUseCase {

  private static final Map<String, String> SORTABLE = Map.of(
      "id", "id", "title", "title", "url", "url", "clickcount", "clickCount", "createdat", "createdAt");
  private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id"));

  private final FavoriteLinkRepository linkRepository;
  private final AppUserRepository userRepository;

  public AdminUserLinkListUseCase(FavoriteLinkRepository linkRepository, AppUserRepository userRepository) {
    this.linkRepository = linkRepository;
    this.userRepository = userRepository;
  }

  @Transactional(readOnly = true)
  public PageResponse<AdminUserLinkListResponse> processList(Long userId, AdminUserLinkListRequest request) {
    if (!userRepository.existsById(userId)) {
      throw new NotFoundException("USER_NOT_FOUND", "User not found");
    }
    Pageable pageable = PageRequest.of(request.pageOrDefault(), request.sizeOrDefault(),
        SortParser.parse(request.sort(), SORTABLE, DEFAULT_SORT));
    return PageResponse.from(
        linkRepository.searchByUser(userId, SearchPattern.contains(request.query()), pageable),
        AdminUserLinkListResponse::from);
  }
}
