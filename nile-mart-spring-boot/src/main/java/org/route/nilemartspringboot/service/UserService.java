package org.route.nilemartspringboot.service;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.route.nilemartspringboot.enums.AccountStatus;
import org.route.nilemartspringboot.exception.UserException;
import org.route.nilemartspringboot.model.User;
import org.route.nilemartspringboot.repository.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Finds a user entity by its id, for services that need the entity rather than a response.
     *
     * @param id the user id
     * @return the matching user
     * @throws UserException with {@link HttpStatus#NOT_FOUND} if the user does not exist
     */
    User findUser(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("user with id: {} not found", id);
                    return new UserException("User with id: " + id + " not found", HttpStatus.NOT_FOUND);
                });
    }

    @Override
    public UserDetails loadUserByUsername(@NonNull String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("user with email: {} not found", email);
                    return new UserException("User with email: " + email + " not found", HttpStatus.NOT_FOUND);
                });

        // fully qualified because our entity is also called User
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getHashPassword())
                .authorities(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
                .accountLocked(AccountStatus.BLOCKED == user.getAccountStatus())
                .build();
    }
}
