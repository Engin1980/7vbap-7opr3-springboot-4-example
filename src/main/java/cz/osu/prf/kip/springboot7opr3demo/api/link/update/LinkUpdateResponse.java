package cz.osu.prf.kip.springboot7opr3demo.api.link.update;

import java.time.Instant;

import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLink;

public record LinkUpdateResponse(Long id, String title, String url, long clickCount, Instant createdAt, Instant updatedAt) {

  public static LinkUpdateResponse from(FavoriteLink link) {
    return new LinkUpdateResponse(link.getId(), link.getTitle(), link.getUrl(), link.getClickCount(),
        link.getCreatedAt(), link.getUpdatedAt());
  }
}
