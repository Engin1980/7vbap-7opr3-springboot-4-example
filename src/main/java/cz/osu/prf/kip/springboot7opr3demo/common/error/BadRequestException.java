package cz.osu.prf.kip.springboot7opr3demo.common.error;

/** Maps to HTTP 400 for business-level validation failures. */
public class BadRequestException extends RuntimeException {

  private final String code;

  public BadRequestException(String code, String message) {
    super(message);
    this.code = code;
  }

  public String getCode() {
    return code;
  }
}
