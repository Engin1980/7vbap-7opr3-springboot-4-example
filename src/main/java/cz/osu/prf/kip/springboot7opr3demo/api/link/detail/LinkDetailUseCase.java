package cz.osu.prf.kip.springboot7opr3demo.api.link.detail;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.NotFoundException;
import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLinkRepository;

@Service
public class LinkDetailUseCase {

  private final FavoriteLinkRepository repository;

  public LinkDetailUseCase(FavoriteLinkRepository repository) {
    this.repository = repository;
  }

  /** Someone else's link is reported as 404, the same as a link that does not exist. */
  @Transactional(readOnly = true)
  public LinkDetailResponse processDetail(Long userId, Long linkId) {
    return repository.findByIdAndUserId(linkId, userId)
        .map(LinkDetailResponse::from)
        .orElseThrow(() -> new NotFoundException("LINK_NOT_FOUND", "Link not found"));
  }
}
