package cz.osu.prf.kip.springboot7opr3demo.api.link.create;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.osu.prf.kip.springboot7opr3demo.common.error.ConflictException;
import cz.osu.prf.kip.springboot7opr3demo.common.error.UnauthorizedException;
import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRepository;
import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLink;
import cz.osu.prf.kip.springboot7opr3demo.model.FavoriteLinkRepository;
import cz.osu.prf.kip.springboot7opr3demo.services.LinkUrlNormalizer;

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
    String url = request.url().trim();
    String urlHash = LinkUrlNormalizer.hash(url);
    if (linkRepository.existsByUserIdAndUrlHash(userId, urlHash)) {
      throw duplicate();
    }
    FavoriteLink link = new FavoriteLink();
    link.setUserId(userId);
    link.setTitle(request.title().trim());
    link.setUrl(url);
    link.setUrlHash(urlHash);
    try {
      return LinkCreateResponse.from(linkRepository.saveAndFlush(link));
    } catch (DataIntegrityViolationException ex) {
      throw duplicate(); // two parallel requests: the unique index (user_id, url_hash) decides
    }
  }

  private static ConflictException duplicate() {
    return new ConflictException("LINK_ALREADY_EXISTS", "You already have a link with this URL");
  }
}
