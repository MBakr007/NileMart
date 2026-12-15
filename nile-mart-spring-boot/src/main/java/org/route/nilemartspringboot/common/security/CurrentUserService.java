package org.route.nilemartspringboot.common.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private CustomerUserDetails getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                !(authentication.getPrincipal()
                        instanceof CustomerUserDetails userDetails)) {

            throw new AccessDeniedException(
                    "No authenticated customer"
            );
        }

        return userDetails;
    }

    /** The id of the logged-in user, whatever their role. */
    public Integer getCurrentUserId() {
        return getCurrentUser().getCustomerId();
    }

    public Integer getCurrentCustomerId() {
        return getCurrentUser().getCustomerId();
    }
}
