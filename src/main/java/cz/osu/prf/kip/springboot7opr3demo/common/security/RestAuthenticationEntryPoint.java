package cz.osu.prf.kip.springboot7opr3demo.common.security;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** 401 for missing, invalid or expired access token. */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

  private final SecurityErrorWriter writer;

  public RestAuthenticationEntryPoint(SecurityErrorWriter writer) {
    this.writer = writer;
  }

  @Override
  public void commence(HttpServletRequest request, HttpServletResponse response,
      AuthenticationException authException) throws IOException {
    response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
    writer.write(request, response, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED",
        "Authentication is required or the access token is invalid or expired");
  }
}
