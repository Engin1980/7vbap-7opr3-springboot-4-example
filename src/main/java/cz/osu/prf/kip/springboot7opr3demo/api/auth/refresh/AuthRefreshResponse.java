package cz.osu.prf.kip.springboot7opr3demo.api.auth.refresh;

/** New access token and a new (rotated) refresh token. The old refresh token is no longer valid. */
public record AuthRefreshResponse(
    String accessToken,
    String tokenType,
    long expiresInSeconds,
    String refreshToken,
    long refreshExpiresInSeconds) {
}
