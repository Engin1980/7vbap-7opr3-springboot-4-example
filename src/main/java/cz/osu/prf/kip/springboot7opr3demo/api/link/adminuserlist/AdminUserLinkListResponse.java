package cz.osu.prf.kip.springboot7opr3demo.api.link.adminuserlist;

import java.time.Instant;

import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLink;

public record AdminUserLinkListResponse(Long userId, Long id, String title, String url, long clickCount, Instant createdAt, Instant updatedAt) {

  public static AdminUserLinkListResponse from(FavoriteLink link) {
    return new AdminUserLinkListResponse(link.getUserId(), link.getId(), link.getTitle(), link.getUrl(), link.getClickCount(),
        link.getCreatedAt(), link.getUpdatedAt());
  }
}
