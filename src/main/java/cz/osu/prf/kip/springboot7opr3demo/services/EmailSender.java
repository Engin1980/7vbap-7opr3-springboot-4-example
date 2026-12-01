package cz.osu.prf.kip.springboot7opr3demo.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Sends e-mails through the SMTP server configured in .env. It runs asynchronously and only after the
 * transaction that requested the e-mail has committed, and a failure never reaches the caller: the user
 * can simply ask for a new e-mail (resend-verification, forgot-password).
 */
@Service
public class EmailSender {

  private static final Logger log = LoggerFactory.getLogger(EmailSender.class);

  private final JavaMailSender mailSender;
  private final String from;
  private final String baseUrl;
  private final long verificationTtlHours;
  private final String passwordResetUrl;
  private final long passwordResetTtlMinutes;

  public EmailSender(JavaMailSender mailSender,
      @Value("${app.mail.from}") String from,
      @Value("${app.base-url}") String baseUrl,
      @Value("${app.email-verification.ttl-hours}") long verificationTtlHours,
      @Value("${app.frontend.password-reset-url}") String passwordResetUrl,
      @Value("${app.password-reset.ttl-minutes}") long passwordResetTtlMinutes) {
    this.mailSender = mailSender;
    this.from = from;
    this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    this.verificationTtlHours = verificationTtlHours;
    this.passwordResetUrl = passwordResetUrl;
    this.passwordResetTtlMinutes = passwordResetTtlMinutes;
  }

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onVerificationEmail(VerificationEmailEvent event) {
    String link = baseUrl + "/api/auth/verify-email?token=" + event.token();
    String text = "Hello,\n\n"
        + "please confirm your e-mail address by opening this link:\n\n"
        + link + "\n\n"
        + "The link is valid for " + verificationTtlHours + " hours and can be used once. "
        + "If you did not register, just ignore this message.\n";
    send(event.to(), "Confirm your e-mail address", text, "Verification", event.userId());
  }

  /** The link leads to a page of the frontend, where the user enters the new password. */
  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onPasswordResetEmail(PasswordResetEmailEvent event) {
    String separator = passwordResetUrl.contains("?") ? "&" : "?";
    String link = passwordResetUrl + separator + "token=" + event.token();
    String text = "Hello,\n\n"
        + "somebody asked to reset the password of your account. To choose a new password open this link:\n\n"
        + link + "\n\n"
        + "The link is valid for " + passwordResetTtlMinutes + " minutes and can be used once. "
        + "If you did not ask for it, ignore this message, your password stays the same.\n";
    send(event.to(), "Reset your password", text, "Password reset", event.userId());
  }

  private void send(String to, String subject, String text, String kind, Long userId) {
    try {
      SimpleMailMessage message = new SimpleMailMessage();
      message.setFrom(from);
      message.setTo(to);
      message.setSubject(subject);
      message.setText(text);
      mailSender.send(message);
      log.info("{} e-mail was sent for userId={}", kind, userId);
    } catch (Exception ex) {
      // Not logging the exception message: it can contain the recipient address.
      log.error("{} e-mail for userId={} could not be sent ({})", kind, userId, ex.getClass().getSimpleName());
    }
  }
}
