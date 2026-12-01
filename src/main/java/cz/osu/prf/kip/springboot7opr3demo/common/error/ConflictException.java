package cz.osu.prf.kip.springboot7opr3demo.common.error;

/** Maps to HTTP 409. */
public class ConflictException extends RuntimeException {

  private final String code;

  public ConflictException(String code, String message) {
    super(message);
    this.code = code;
  }

  public String getCode() {
    return code;
  }
}
