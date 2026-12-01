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
 * registering transaction has committed, and a failure never reaches the caller: the user can ask for
 * a new e-mail with /api/auth/resend-verification.
 */
@Service
public class EmailSender {

  private static final Logger log = LoggerFactory.getLogger(EmailSender.class);

  private final JavaMailSender mailSender;
  private final String from;
  private final String baseUrl;
  private final long ttlHours;

  public EmailSender(JavaMailSender mailSender,
      @Value("${app.mail.from}") String from,
      @Value("${app.base-url}") String baseUrl,
      @Value("${app.email-verification.ttl-hours}") long ttlHours) {
    this.mailSender = mailSender;
    this.from = from;
    this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    this.ttlHours = ttlHours;
  }

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onVerificationEmail(VerificationEmailEvent event) {
    try {
      SimpleMailMessage message = new SimpleMailMessage();
      message.setFrom(from);
      message.setTo(event.to());
      message.setSubject("Confirm your e-mail address");
      message.setText("Hello,\n\n"
          + "please confirm your e-mail address by opening this link:\n\n"
          + baseUrl + "/api/auth/verify-email?token=" + event.token() + "\n\n"
          + "The link is valid for " + ttlHours + " hours and can be used once. "
          + "If you did not register, just ignore this message.\n");
      mailSender.send(message);
      log.info("Verification e-mail was sent for userId={}", event.userId());
    } catch (Exception ex) {
      // Not logging the exception message: it can contain the recipient address.
      log.error("Verification e-mail for userId={} could not be sent ({})", event.userId(),
          ex.getClass().getSimpleName());
    }
  }
}
