package cz.osu.prf.kip.springboot7opr3demo.api.auth.forgotpassword;

/** The same text for every address, so the endpoint does not reveal which e-mails are registered. */
public record AuthForgotPasswordResponse(String message) {

  public static AuthForgotPasswordResponse accepted() {
    return new AuthForgotPasswordResponse(
        "If the address belongs to a confirmed account, an e-mail with a link to reset the password is on its way");
  }
}
