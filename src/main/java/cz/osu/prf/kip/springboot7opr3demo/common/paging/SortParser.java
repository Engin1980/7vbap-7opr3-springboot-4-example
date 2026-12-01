package cz.osu.prf.kip.springboot7opr3demo.common.paging;

import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Sort;

/** Turns "field[,asc|desc]" into a Sort, accepting only whitelisted fields. */
public final class SortParser {

  private SortParser() {
  }

  /**
   * @param sort         the raw value, may be null/blank (then {@code defaultSort} is used)
   * @param allowed      lower-case request name to entity property, e.g. "createdat" to "createdAt"
   * @param defaultSort  used when no sort was requested or the field is unknown
   */
  public static Sort parse(String sort, Map<String, String> allowed, Sort defaultSort) {
    if (sort == null || sort.isBlank()) {
      return defaultSort;
    }
    String[] parts = sort.split(",");
    String property = allowed.get(parts[0].trim().toLowerCase(Locale.ROOT));
    if (property == null) {
      return defaultSort;
    }
    Sort.Direction direction = parts.length > 1 && parts[1].trim().equalsIgnoreCase("desc")
        ? Sort.Direction.DESC : Sort.Direction.ASC;
    Sort.Order main = new Sort.Order(direction, property);
    // id as a tie-breaker keeps the pages stable
    return property.equals("id") ? Sort.by(main) : Sort.by(main, Sort.Order.asc("id"));
  }
}
