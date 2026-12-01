package cz.osu.prf.kip.springboot7opr3demo.common.error;

/** Maps to HTTP 404. Also used for records that belong to somebody else, so their existence is not revealed. */
public class NotFoundException extends RuntimeException {

  private final String code;

  public NotFoundException(String code, String message) {
    super(message);
    this.code = code;
  }

  public String getCode() {
    return code;
  }
}
