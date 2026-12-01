package cz.osu.prf.kip.springboot7opr3demo.common.error;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import cz.osu.prf.kip.springboot7opr3demo.common.logging.RequestLogAttributes;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.NoHandlerFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(BindException.class) // also covers MethodArgumentNotValidException
  ResponseEntity<ApiError> handleValidation(BindException ex, WebRequest request) {
    List<String> details = ex.getBindingResult().getFieldErrors().stream()
        .map(e -> e.getField() + ": " + e.getDefaultMessage())
        .toList();
    return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed", request, details);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex, WebRequest request) {
    return build(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST", "Malformed or missing request body", request, List.of());
  }

  @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
  ResponseEntity<ApiError> handleNotFound(Exception ex, WebRequest request) {
    return build(HttpStatus.NOT_FOUND, "NOT_FOUND", "Resource not found", request, List.of());
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  ResponseEntity<ApiError> handleMethod(HttpRequestMethodNotSupportedException ex, WebRequest request) {
    return build(HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED", ex.getMessage(), request, List.of());
  }

  @ExceptionHandler(ForbiddenException.class)
  ResponseEntity<ApiError> handleForbidden(ForbiddenException ex, WebRequest request) {
    return build(HttpStatus.FORBIDDEN, ex.getCode(), ex.getMessage(), request, List.of());
  }

  @ExceptionHandler(GoneException.class)
  ResponseEntity<ApiError> handleGone(GoneException ex, WebRequest request) {
    return build(HttpStatus.GONE, ex.getCode(), ex.getMessage(), request, List.of());
  }

  @ExceptionHandler(NotFoundException.class)
  ResponseEntity<ApiError> handleNotFoundException(NotFoundException ex, WebRequest request) {
    return build(HttpStatus.NOT_FOUND, ex.getCode(), ex.getMessage(), request, List.of());
  }

  @ExceptionHandler(BadRequestException.class)
  ResponseEntity<ApiError> handleBadRequest(BadRequestException ex, WebRequest request) {
    return build(HttpStatus.BAD_REQUEST, ex.getCode(), ex.getMessage(), request, List.of());
  }

  @ExceptionHandler(UnauthorizedException.class)
  ResponseEntity<ApiError> handleUnauthorized(UnauthorizedException ex, WebRequest request) {
    return build(HttpStatus.UNAUTHORIZED, ex.getCode(), ex.getMessage(), request, List.of());
  }

  @ExceptionHandler(ConflictException.class)
  ResponseEntity<ApiError> handleConflict(ConflictException ex, WebRequest request) {
    return build(HttpStatus.CONFLICT, ex.getCode(), ex.getMessage(), request, List.of());
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  ResponseEntity<ApiError> handleIntegrity(DataIntegrityViolationException ex, WebRequest request) {
    log.warn("Data integrity violation", ex);
    return build(HttpStatus.CONFLICT, "DATA_CONFLICT", "Request conflicts with existing data", request, List.of());
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<ApiError> handleUnexpected(Exception ex, WebRequest request) {
    log.error("Unhandled exception", ex);
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Unexpected server error", request, List.of());
  }

  private ResponseEntity<ApiError> build(HttpStatusCode status, String code, String message,
      WebRequest request, List<String> details) {
    request.setAttribute(RequestLogAttributes.ERROR_CODE, code, WebRequest.SCOPE_REQUEST);
    HttpStatus http = HttpStatus.valueOf(status.value());
    String path = request instanceof ServletWebRequest swr ? swr.getRequest().getRequestURI() : "";
    ApiError body = new ApiError(Instant.now(), http.value(), http.getReasonPhrase(), code, message, path, details);
    return ResponseEntity.status(http).body(body);
  }
}
