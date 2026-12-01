package cz.osu.prf.kip.springboot7opr3demo.common.error;

/** Maps to HTTP 410. */
public class GoneException extends RuntimeException {

  private final String code;

  public GoneException(String code, String message) {
    super(message);
    this.code = code;
  }

  public String getCode() {
    return code;
  }
}
