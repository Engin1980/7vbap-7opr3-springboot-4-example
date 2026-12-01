package cz.osu.prf.kip.springboot7opr3demo.api.link.open;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.NotFoundException;
import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLinkRepository;

@Service
public class LinkOpenUseCase {

  private final FavoriteLinkRepository repository;

  public LinkOpenUseCase(FavoriteLinkRepository repository) {
    this.repository = repository;
  }

  /** "Opening" a link only increments its counter by 1, nothing else changes (not even updated_at). */
  @Transactional
  public LinkOpenResponse processOpen(Long userId, Long linkId) {
    if (repository.incrementClickCount(linkId, userId) == 0) {
      throw new NotFoundException("LINK_NOT_FOUND", "Link not found");
    }
    return repository.findByIdAndUserId(linkId, userId)
        .map(LinkOpenResponse::from)
        .orElseThrow(() -> new NotFoundException("LINK_NOT_FOUND", "Link not found"));
  }
}
