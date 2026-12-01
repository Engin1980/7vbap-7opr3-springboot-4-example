package cz.osu.prf.kip.springboot7opr3demo.common.error;

/** Maps to HTTP 403. */
public class ForbiddenException extends RuntimeException {

  private final String code;

  public ForbiddenException(String code, String message) {
    super(message);
    this.code = code;
  }

  public String getCode() {
    return code;
  }
}
