package cz.osu.prf.kip.springboot7opr3demo.api.link.open;

import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLink;

public record LinkOpenResponse(Long id, String url, long clickCount) {

  public static LinkOpenResponse from(FavoriteLink link) {
    return new LinkOpenResponse(link.getId(), link.getUrl(), link.getClickCount());
  }
}
