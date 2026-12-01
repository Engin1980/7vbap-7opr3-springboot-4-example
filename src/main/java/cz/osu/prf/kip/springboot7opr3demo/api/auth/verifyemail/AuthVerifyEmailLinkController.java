package cz.osu.prf.kip.springboot7opr3demo.api.auth.verifyemail;

import java.net.URI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cz.osu.prf.kip.springboot7opr3demo.common.error.BadRequestException;
import cz.osu.prf.kip.springboot7opr3demo.common.error.GoneException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Target of the link in the e-mail. This is a deliberate exception to "write operations use a JSON body":
 * a link clicked in a mail client can only be a GET with a query parameter.
 *
 * <p>The user clicks it in a browser, so with FRONTEND_EMAIL_VERIFIED_URL configured the answer is a redirect
 * to a page of the frontend with the outcome in {@code ?status=}. The redirect target comes only from the
 * configuration (never from the request), so it cannot be abused as an open redirect, and the token is
 * never put into it. Without the configuration the endpoint answers with JSON like the POST variant.
 */
@RestController
@Tag(name = "Auth")
public class AuthVerifyEmailLinkController {

  private final AuthVerifyEmailUseCase useCase;
  private final String frontendUrl;

  public AuthVerifyEmailLinkController(AuthVerifyEmailUseCase useCase,
      @Value("${app.frontend.email-verified-url:}") String frontendUrl) {
    this.useCase = useCase;
    this.frontendUrl = frontendUrl == null ? "" : frontendUrl.trim();
  }

  @GetMapping("/api/auth/verify-email")
  @SecurityRequirements
  @Operation(summary = "Confirm the e-mail address (the link from the e-mail). Redirects to the frontend page "
      + "with ?status=verified|already-verified|expired|invalid when FRONTEND_EMAIL_VERIFIED_URL is set")
  public ResponseEntity<?> verify(@RequestParam(required = false) String token) {
    if (frontendUrl.isEmpty()) {
      return ResponseEntity.ok(useCase.processVerify(token));
    }
    String status;
    try {
      status = useCase.processVerify(token).alreadyVerified() ? "already-verified" : "verified";
    } catch (GoneException ex) {
      status = "expired";
    } catch (BadRequestException ex) {
      status = "invalid";
    }
    String separator = frontendUrl.contains("?") ? "&" : "?";
    return ResponseEntity.status(HttpStatus.FOUND)
        .header(HttpHeaders.LOCATION, URI.create(frontendUrl + separator + "status=" + status).toString())
        .build();
  }
}
