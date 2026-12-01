package cz.osu.prf.kip.springboot7opr3demo.api.link.list;

import java.time.Instant;

import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLink;

public record LinkListResponse(Long id, String title, String url, long clickCount, Instant createdAt, Instant updatedAt) {

  public static LinkListResponse from(FavoriteLink link) {
    return new LinkListResponse(link.getId(), link.getTitle(), link.getUrl(), link.getClickCount(),
        link.getCreatedAt(), link.getUpdatedAt());
  }
}
