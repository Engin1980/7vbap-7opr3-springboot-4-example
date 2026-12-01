package cz.osu.prf.kip.springboot7opr3demo.services;

import java.util.Locale;

/**
 * Decides when two links of one user are "the same URL": trim, lower case, strip trailing slashes. The rule
 * is deliberately simple and identical to the SQL in migration V7, so existing rows get the same hash.
 * Consequence: paths that differ only in letter case are treated as duplicates.
 */
public final class LinkUrlNormalizer {

  private LinkUrlNormalizer() {
  }

  public static String normalize(String url) {
    String normalized = url.trim().toLowerCase(Locale.ROOT);
    int end = normalized.length();
    while (end > 0 && normalized.charAt(end - 1) == '/') {
      end--;
    }
    return normalized.substring(0, end);
  }

  /** Hash stored in favorite_link.url_hash (unique together with user_id). */
  public static String hash(String url) {
    return TokenHasher.sha256Hex(normalize(url));
  }
}
