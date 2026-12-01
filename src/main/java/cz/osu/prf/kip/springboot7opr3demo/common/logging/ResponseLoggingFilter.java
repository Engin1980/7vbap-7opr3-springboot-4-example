package cz.osu.prf.kip.springboot7opr3demo.common.logging;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Logs the result of every request to the selected paths: method, path, status, processing time
 * and the error code (if any). It runs before everything else (incl. Spring Security), so it also
 * sees 401/403/404 responses that never reach a controller.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ResponseLoggingFilter extends OncePerRequestFilter {

  private static final Logger log = LoggerFactory.getLogger("http.response");

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return !LoggedPaths.matches(request.getRequestURI());
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    long start = System.nanoTime();
    try {
      chain.doFilter(request, response);
    } finally {
      long ms = (System.nanoTime() - start) / 1_000_000;
      Object code = request.getAttribute(RequestLogAttributes.ERROR_CODE);
      if (code != null) {
        log.info("<-- {} {} {} ({} ms) code={}", request.getMethod(), request.getRequestURI(),
            response.getStatus(), ms, code);
      } else {
        log.info("<-- {} {} {} ({} ms)", request.getMethod(), request.getRequestURI(), response.getStatus(), ms);
      }
    }
  }
}
