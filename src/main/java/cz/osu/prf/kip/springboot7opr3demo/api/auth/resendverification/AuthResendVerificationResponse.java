package cz.osu.prf.kip.springboot7opr3demo.api.auth.resendverification;

/** The same text for every address, so the endpoint does not reveal which e-mails are registered. */
public record AuthResendVerificationResponse(String message) {

  public static AuthResendVerificationResponse accepted() {
    return new AuthResendVerificationResponse(
        "If the address is registered and not confirmed yet, a new confirmation e-mail is on its way");
  }
}
