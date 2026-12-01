package cz.osu.prf.kip.springboot7opr3demo.common.logging;

import java.util.List;

import org.springframework.http.server.PathContainer;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

/** Paths whose requests are logged. Everything else (e.g. Swagger UI static assets) is skipped. */
public final class LoggedPaths {

  public static final String[] PATTERNS = {"/api/**", "/health*", "/swagger-ui.html", "/v3/api-docs/**"};

  private static final List<PathPattern> COMPILED = java.util.Arrays.stream(PATTERNS)
      .map(p -> PathPatternParser.defaultInstance.parse(p))
      .toList();

  private LoggedPaths() {
  }

  public static boolean matches(String requestUri) {
    PathContainer path = PathContainer.parsePath(requestUri);
    return COMPILED.stream().anyMatch(p -> p.matches(path));
  }
}
