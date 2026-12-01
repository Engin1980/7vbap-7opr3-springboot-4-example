package cz.osu.prf.kip.springboot7opr3demo.common.paging;

import java.util.Locale;

/** Builds a case-insensitive "contains" LIKE pattern for queries that use {@code escape '!'}. */
public final class SearchPattern {

  private SearchPattern() {
  }

  /** Blank input matches everything. Special characters ({@code ! % _}) are matched literally. */
  public static String contains(String query) {
    if (query == null || query.isBlank()) {
      return "%";
    }
    String escaped = query.trim().toLowerCase(Locale.ROOT)
        .replace("!", "!!").replace("%", "!%").replace("_", "!_");
    return "%" + escaped + "%";
  }
}
