package cz.osu.prf.kip.springboot7opr3demo.services;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import cz.osu.prf.kip.springboot7opr3demo.common.security.AuthenticatedUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUser;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;

/** Issues and verifies HS256-signed JWT access tokens. The token carries only the user id and role. */
@Service
public class JwtService {

  private static final String CLAIM_ROLE = "role";

  private final JwtEncoder encoder;
  private final JwtDecoder decoder;
  private final Duration accessTtl;

  public JwtService(@Value("${app.jwt.secret}") String secret,
      @Value("${app.jwt.access-ttl-minutes}") long accessTtlMinutes) {
    byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
    if (keyBytes.length < 32) {
      throw new IllegalStateException("JWT_SECRET must be at least 32 characters long");
    }
    SecretKey key = new SecretKeySpec(keyBytes, "HmacSHA256");
    this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
    this.decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    this.accessTtl = Duration.ofMinutes(accessTtlMinutes);
  }

  public String createAccessToken(AppUser user) {
    Instant now = Instant.now();
    JwtClaimsSet claims = JwtClaimsSet.builder()
        .subject(String.valueOf(user.getId()))
        .issuedAt(now)
        .expiresAt(now.plus(accessTtl))
        .claim(CLAIM_ROLE, user.getRole().name())
        .build();
    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
    return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
  }

  public long getAccessTtlSeconds() {
    return accessTtl.toSeconds();
  }

  /** Returns the user for a valid (signature + expiry) token, otherwise empty. */
  public Optional<AuthenticatedUser> verifyAccessToken(String token) {
    try {
      Jwt jwt = decoder.decode(token);
      Long id = Long.valueOf(jwt.getSubject());
      AppUserRole role = AppUserRole.valueOf(jwt.getClaimAsString(CLAIM_ROLE));
      return Optional.of(new AuthenticatedUser(id, role));
    } catch (JwtException | IllegalArgumentException | NullPointerException ex) {
      return Optional.empty();
    }
  }
}
