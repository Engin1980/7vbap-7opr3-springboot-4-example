package cz.osu.prf.kip.springboot7opr3demo.services;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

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

/**
 * Issues and verifies HS256-signed JWTs. There are two kinds, told apart by the "token_type" claim,
 * so a refresh token can never be used as an access token and vice versa.
 */
@Service
public class JwtService {

  private static final String CLAIM_ROLE = "role";
  private static final String CLAIM_TYPE = "token_type";
  private static final String TYPE_ACCESS = "access";
  private static final String TYPE_REFRESH = "refresh";

  /** A freshly issued refresh token (the JWT string) and when it expires. */
  public record IssuedRefreshToken(String token, Instant expiresAt) {
  }

  private final JwtEncoder encoder;
  private final JwtDecoder decoder;
  private final Duration accessTtl;
  private final Duration refreshTtl;

  public JwtService(@Value("${app.jwt.secret}") String secret,
      @Value("${app.jwt.access-ttl-minutes}") long accessTtlMinutes,
      @Value("${app.jwt.refresh-ttl-days}") long refreshTtlDays) {
    byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
    if (keyBytes.length < 32) {
      throw new IllegalStateException("JWT_SECRET must be at least 32 characters long");
    }
    SecretKey key = new SecretKeySpec(keyBytes, "HmacSHA256");
    this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
    this.decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    this.accessTtl = Duration.ofMinutes(accessTtlMinutes);
    this.refreshTtl = Duration.ofDays(refreshTtlDays);
  }

  public String createAccessToken(AppUser user) {
    Instant now = Instant.now();
    JwtClaimsSet claims = JwtClaimsSet.builder()
        .subject(String.valueOf(user.getId()))
        .issuedAt(now)
        .expiresAt(now.plus(accessTtl))
        .claim(CLAIM_TYPE, TYPE_ACCESS)
        .claim(CLAIM_ROLE, user.getRole().name())
        .build();
    return encode(claims);
  }

  public IssuedRefreshToken createRefreshToken(AppUser user) {
    Instant now = Instant.now();
    Instant expiresAt = now.plus(refreshTtl);
    JwtClaimsSet claims = JwtClaimsSet.builder()
        .subject(String.valueOf(user.getId()))
        .issuedAt(now)
        .expiresAt(expiresAt)
        .id(UUID.randomUUID().toString()) // makes every refresh token unique
        .claim(CLAIM_TYPE, TYPE_REFRESH)
        .build();
    return new IssuedRefreshToken(encode(claims), expiresAt);
  }

  public long getAccessTtlSeconds() {
    return accessTtl.toSeconds();
  }

  public long getRefreshTtlSeconds() {
    return refreshTtl.toSeconds();
  }

  /** Returns the user for a valid (signature, expiry, type=access) access token, otherwise empty. */
  public Optional<AuthenticatedUser> verifyAccessToken(String token) {
    return decode(token, TYPE_ACCESS).map(jwt -> {
      try {
        return new AuthenticatedUser(Long.valueOf(jwt.getSubject()),
            AppUserRole.valueOf(jwt.getClaimAsString(CLAIM_ROLE)));
      } catch (IllegalArgumentException | NullPointerException ex) {
        return null;
      }
    });
  }

  /** Returns the user id for a valid (signature, expiry, type=refresh) refresh token, otherwise empty. */
  public Optional<Long> verifyRefreshToken(String token) {
    return decode(token, TYPE_REFRESH).map(jwt -> {
      try {
        return Long.valueOf(jwt.getSubject());
      } catch (NumberFormatException ex) {
        return null;
      }
    });
  }

  private Optional<Jwt> decode(String token, String expectedType) {
    try {
      Jwt jwt = decoder.decode(token);
      return expectedType.equals(jwt.getClaimAsString(CLAIM_TYPE)) ? Optional.of(jwt) : Optional.empty();
    } catch (JwtException ex) {
      return Optional.empty();
    }
  }

  private String encode(JwtClaimsSet claims) {
    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
    return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
  }
}
