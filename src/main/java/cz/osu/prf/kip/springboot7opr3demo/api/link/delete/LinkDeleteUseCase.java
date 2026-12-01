package cz.osu.prf.kip.springboot7opr3demo.api.link.delete;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.NotFoundException;
import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLinkRepository;

@Service
public class LinkDeleteUseCase {

  private final FavoriteLinkRepository repository;

  public LinkDeleteUseCase(FavoriteLinkRepository repository) {
    this.repository = repository;
  }

  @Transactional
  public void processDelete(Long userId, Long linkId) {
    if (repository.deleteByIdAndUserId(linkId, userId) == 0) {
      throw new NotFoundException("LINK_NOT_FOUND", "Link not found");
    }
  }
}
