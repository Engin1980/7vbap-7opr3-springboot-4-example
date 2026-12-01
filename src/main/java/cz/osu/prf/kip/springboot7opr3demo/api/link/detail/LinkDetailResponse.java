package cz.osu.prf.kip.springboot7opr3demo.api.link.detail;

import java.time.Instant;

import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLink;

public record LinkDetailResponse(Long id, String title, String url, long clickCount, Instant createdAt,
    Instant updatedAt) {

  public static LinkDetailResponse from(FavoriteLink link) {
    return new LinkDetailResponse(link.getId(), link.getTitle(), link.getUrl(), link.getClickCount(),
        link.getCreatedAt(), link.getUpdatedAt());
  }
}
