package cz.osu.prf.kip.springboot7opr3demo.api.link.update;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.ConflictException;
import cz.osu.prf.kip.springboot7opr3demo.common.error.NotFoundException;
import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLink;
import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLinkRepository;
import cz.osu.prf.kip.springboot7opr3demo.services.LinkUrlNormalizer;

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
    String url = request.url().trim();
    String urlHash = LinkUrlNormalizer.hash(url);
    // Another link of the same user with this URL is a duplicate; changing the URL of this very link is fine.
    if (repository.existsByUserIdAndUrlHashAndIdNot(userId, urlHash, linkId)) {
      throw duplicate();
    }
    link.setTitle(request.title().trim());
    link.setUrl(url);
    link.setUrlHash(urlHash);
    try {
      return LinkUpdateResponse.from(repository.saveAndFlush(link));
    } catch (DataIntegrityViolationException ex) {
      throw duplicate();
    }
  }

  private static ConflictException duplicate() {
    return new ConflictException("LINK_ALREADY_EXISTS", "You already have a link with this URL");
  }
}
