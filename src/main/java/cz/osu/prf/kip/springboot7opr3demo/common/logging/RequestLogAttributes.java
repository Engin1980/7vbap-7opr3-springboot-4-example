package cz.osu.prf.kip.springboot7opr3demo.common.logging;

/** Request attribute names used to pass information to the response log line. */
public final class RequestLogAttributes {

  /** Error code of the unified error response (ApiError.code), set by the error handlers. */
  public static final String ERROR_CODE = RequestLogAttributes.class.getName() + ".ERROR_CODE";

  private RequestLogAttributes() {
  }
}
