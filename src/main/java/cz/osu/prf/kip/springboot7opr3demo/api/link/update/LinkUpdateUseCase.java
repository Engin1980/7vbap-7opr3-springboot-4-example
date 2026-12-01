package cz.osu.prf.kip.springboot7opr3demo.api.link.update;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.NotFoundException;
import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLink;
import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLinkRepository;

@Service
public class LinkUpdateUseCase {

  private final FavoriteLinkRepository repository;

  public LinkUpdateUseCase(FavoriteLinkRepository repository) {
    this.repository = repository;
  }

  /** Someone else's link is reported as 404, the same as a link that does not exist. */
  @Transactional
  public LinkUpdateResponse processUpdate(Long userId, Long linkId, LinkUpdateRequest request) {
    FavoriteLink link = repository.findByIdAndUserId(linkId, userId)
        .orElseThrow(() -> new NotFoundException("LINK_NOT_FOUND", "Link not found"));
    link.setTitle(request.title().trim());
    link.setUrl(request.url().trim());
    return LinkUpdateResponse.from(repository.saveAndFlush(link));
  }
}
