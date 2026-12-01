package cz.osu.prf.kip.springboot7opr3demo.common.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Logs the incoming request: only method and path. The query string, headers and body are
 * never logged because they can contain sensitive data (e-mails, tokens, passwords).
 */
public class RequestLoggingInterceptor implements HandlerInterceptor {

  private static final Logger log = LoggerFactory.getLogger("http.request");

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    log.info("--> {} {}", request.getMethod(), request.getRequestURI());
    return true;
  }
}
