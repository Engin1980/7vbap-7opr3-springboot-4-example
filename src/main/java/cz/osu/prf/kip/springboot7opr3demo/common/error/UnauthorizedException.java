package cz.osu.prf.kip.springboot7opr3demo.common.error;

/** Maps to HTTP 401 (e.g. bad credentials). */
public class UnauthorizedException extends RuntimeException {

  private final String code;

  public UnauthorizedException(String code, String message) {
    super(message);
    this.code = code;
  }

  public String getCode() {
    return code;
  }
}
