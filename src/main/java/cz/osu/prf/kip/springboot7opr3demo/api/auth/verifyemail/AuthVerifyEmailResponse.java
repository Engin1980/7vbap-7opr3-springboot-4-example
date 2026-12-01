package cz.osu.prf.kip.springboot7opr3demo.api.auth.verifyemail;

/** {@code alreadyVerified} is true when the account had been confirmed before (the call is idempotent). */
public record AuthVerifyEmailResponse(boolean verified, boolean alreadyVerified, String message) {
}
