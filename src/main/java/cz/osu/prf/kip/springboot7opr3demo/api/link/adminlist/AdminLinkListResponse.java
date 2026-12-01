package cz.osu.prf.kip.springboot7opr3demo.api.link.adminlist;

import java.time.Instant;

import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLink;

public record AdminLinkListResponse(Long userId, Long id, String title, String url, long clickCount, Instant createdAt, Instant updatedAt) {

  public static AdminLinkListResponse from(FavoriteLink link) {
    return new AdminLinkListResponse(link.getUserId(), link.getId(), link.getTitle(), link.getUrl(), link.getClickCount(),
        link.getCreatedAt(), link.getUpdatedAt());
  }
}
