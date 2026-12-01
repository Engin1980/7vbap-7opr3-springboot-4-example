package cz.osu.prf.kip.springboot7opr3demo.api.link.create;

import java.time.Instant;

import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLink;

public record LinkCreateResponse(Long id, String title, String url, long clickCount, Instant createdAt, Instant updatedAt) {

  public static LinkCreateResponse from(FavoriteLink link) {
    return new LinkCreateResponse(link.getId(), link.getTitle(), link.getUrl(), link.getClickCount(),
        link.getCreatedAt(), link.getUpdatedAt());
  }
}
