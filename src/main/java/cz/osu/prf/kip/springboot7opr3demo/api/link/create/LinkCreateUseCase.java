package cz.osu.prf.kip.springboot7opr3demo.api.link.create;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.UnauthorizedException;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLink;
import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLinkRepository;

@Service
public class LinkCreateUseCase {

  private final FavoriteLinkRepository linkRepository;
  private final AppUserRepository userRepository;

  public LinkCreateUseCase(FavoriteLinkRepository linkRepository, AppUserRepository userRepository) {
    this.linkRepository = linkRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public LinkCreateResponse processCreate(Long userId, LinkCreateRequest request) {
    // The access token of a deleted user is valid until it expires, so check that the owner still exists.
    if (!userRepository.existsById(userId)) {
      throw new UnauthorizedException("UNAUTHORIZED", "User no longer exists");
    }
    FavoriteLink link = new FavoriteLink();
    link.setUserId(userId);
    link.setTitle(request.title().trim());
    link.setUrl(request.url().trim());
    return LinkCreateResponse.from(linkRepository.saveAndFlush(link));
  }
}
