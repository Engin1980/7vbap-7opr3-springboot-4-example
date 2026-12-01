package cz.osu.prf.kip.springboot7opr3demo.common.security;

import cz.osu.prf.kip.springboot7opr3demo.model.AppUserRole;

/** Principal stored in the SecurityContext after the access token is verified. */
public record AuthenticatedUser(Long id, AppUserRole role) {
}
