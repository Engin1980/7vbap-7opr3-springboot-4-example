package cz.osu.prf.kip.springboot7opr3demo.api.user.list;

import java.util.Locale;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.paging.PageResponse;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;

@Service
public class AppUserListUseCase {

  private final AppUserRepository repository;

  public AppUserListUseCase(AppUserRepository repository) {
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public PageResponse<AppUserListResponse> processList(AppUserListRequest request) {
    Pageable pageable = PageRequest.of(request.pageOrDefault(), request.sizeOrDefault(), parseSort(request.sort()));
    return PageResponse.from(repository.search(toPattern(request.query()), pageable), AppUserListResponse::from);
  }

  /** The sort value is already whitelisted by the request validation. id is a tie-breaker for stable paging. */
  private static Sort parseSort(String sort) {
    if (sort == null || sort.isBlank()) {
      return Sort.by(Sort.Order.asc("id"));
    }
    String[] parts = sort.split(",");
    Sort.Direction direction = parts.length > 1 && parts[1].equalsIgnoreCase("desc")
        ? Sort.Direction.DESC : Sort.Direction.ASC;
    Sort.Order main = new Sort.Order(direction, canonicalField(parts[0]));
    return main.getProperty().equals("id") ? Sort.by(main) : Sort.by(main, Sort.Order.asc("id"));
  }

  private static String canonicalField(String field) {
    return switch (field.toLowerCase(Locale.ROOT)) {
      case "email" -> "email";
      case "role" -> "role";
      case "createdat" -> "createdAt";
      default -> "id";
    };
  }

  private static String toPattern(String query) {
    if (query == null || query.isBlank()) {
      return "%";
    }
    String escaped = query.trim().toLowerCase(Locale.ROOT)
        .replace("!", "!!").replace("%", "!%").replace("_", "!_");
    return "%" + escaped + "%";
  }
}
