package cz.osu.prf.kip.springboot7opr3demo.common.security;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import cz.osu.prf.kip.springboot7opr3demo.common.error.ApiError;
import cz.osu.prf.kip.springboot7opr3demo.common.logging.RequestLogAttributes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

/** Writes the unified error object from security filters (outside of @RestControllerAdvice). */
@Component
public class SecurityErrorWriter {

  private final ObjectMapper objectMapper;

  public SecurityErrorWriter(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  public void write(HttpServletRequest request, HttpServletResponse response, HttpStatus status,
      String code, String message) throws IOException {
    request.setAttribute(RequestLogAttributes.ERROR_CODE, code);
    ApiError body = new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), code, message,
        request.getRequestURI(), List.of());
    response.setStatus(status.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");
    objectMapper.writeValue(response.getOutputStream(), body);
  }
}
