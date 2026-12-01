package cz.osu.prf.kip.springboot7opr3demo.common.security;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** 403 for an authenticated user without the required role. */
@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

  private final SecurityErrorWriter writer;

  public RestAccessDeniedHandler(SecurityErrorWriter writer) {
    this.writer = writer;
  }

  @Override
  public void handle(HttpServletRequest request, HttpServletResponse response,
      AccessDeniedException accessDeniedException) throws IOException {
    writer.write(request, response, HttpStatus.FORBIDDEN, "FORBIDDEN",
        "You do not have permission to access this resource");
  }
}
