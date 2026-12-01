package cz.osu.prf.kip.springboot7opr3demo.services;

/** Published inside a transaction; the e-mail is sent only after that transaction commits. */
public record PasswordResetEmailEvent(Long userId, String to, String token) {
}
