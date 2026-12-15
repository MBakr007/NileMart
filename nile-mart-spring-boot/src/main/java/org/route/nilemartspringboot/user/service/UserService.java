package org.route.nilemartspringboot.user.service;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.route.nilemartspringboot.auth.dto.RegisterRequest;
import org.route.nilemartspringboot.common.security.CustomerUserDetails;
import org.route.nilemartspringboot.user.dto.UpdateProfileRequest;
import org.route.nilemartspringboot.user.dto.UserResponse;
import org.route.nilemartspringboot.user.enums.AccountStatus;
import org.route.nilemartspringboot.user.enums.Role;
import org.route.nilemartspringboot.user.exception.UserException;
import org.route.nilemartspringboot.user.mapper.UserMapper;
import org.route.nilemartspringboot.user.model.User;
import org.route.nilemartspringboot.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    /**
     * Finds a user entity by its id, for services that need the entity rather than a response.
     *
     * @param id the user id
     * @return the matching user
     * @throws UserException with {@link HttpStatus#NOT_FOUND} if the user does not exist
     */
    public User findUser(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("user with id: {} not found", id);
                    return new UserException("User with id: " + id + " not found", HttpStatus.NOT_FOUND);
                });
    }

    /**
     * Finds the profile of a user.
     *
     * @throws UserException with {@link HttpStatus#NOT_FOUND} if the user does not exist
     */
    public UserResponse getProfile(Integer userId) {
        log.info("start getting profile of user with id: {}", userId);
        return userMapper.toUserResponse(findUser(userId));
    }

    /**
     * Changes the name and phone of a user. A field that is not sent is kept; the email cannot be changed.
     *
     * @throws UserException with {@link HttpStatus#NOT_FOUND} if the user does not exist
     */
    @Transactional
    public UserResponse updateProfile(Integer userId, UpdateProfileRequest request) {
        log.info("start updating profile of user with id: {}", userId);
        User user = findUser(userId);
        if (request.getName() != null) {
            user.setName(request.getName().trim());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone().trim());
        }
        log.info("updated profile of user with id: {}", userId);
        return userMapper.toUserResponse(user);
    }

    @Transactional
    public User registerUser(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            log.warn("registration rejected, email: {} is already used", email);
            throw new UserException("Email is already registered", HttpStatus.CONFLICT);
        }

        User user = User.builder()
                .name(request.getName().trim())
                .email(email)
                .hashPassword(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone().trim())
                .role(Role.CUSTOMER)
                .accountStatus(AccountStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(user);
        log.info("registered user with id: {}", savedUser.getId());
        return savedUser;
    }

    @Override
    public UserDetails loadUserByUsername(@NonNull String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("user with email: {} not found", email);
                    return new UsernameNotFoundException("User with email: " + email + " not found");
                });

        return new CustomerUserDetails(user);
    }
}
