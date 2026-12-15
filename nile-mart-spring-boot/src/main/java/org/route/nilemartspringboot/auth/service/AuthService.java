package org.route.nilemartspringboot.auth.service;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.auth.dto.AuthResponse;
import org.route.nilemartspringboot.auth.dto.LoginRequest;
import org.route.nilemartspringboot.auth.dto.RegisterRequest;
import org.route.nilemartspringboot.cart.service.CartService;
import org.route.nilemartspringboot.common.security.CustomerUserDetails;
import org.route.nilemartspringboot.common.security.JwtService;
import org.route.nilemartspringboot.user.exception.UserException;
import org.route.nilemartspringboot.user.model.User;
import org.route.nilemartspringboot.user.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class AuthService {

    private static final String TOKEN_TYPE = "Bearer";

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtService jwtService;
    private final CartService cartService;

    public AuthService(AuthenticationManager authenticationManager, UserService userService, JwtService jwtService,
                       CartService cartService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.jwtService = jwtService;
        this.cartService = cartService;
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail().trim().toLowerCase(), request.getPassword()));

        // the password is already checked here, so only a correct password learns that the account is blocked
        CustomerUserDetails userDetails = (CustomerUserDetails) authentication.getPrincipal();
        if (userDetails.isBlocked()) {
            log.warn("login rejected, user: {} is blocked", userDetails.getUsername());
            throw new UserException("Account is blocked", HttpStatus.FORBIDDEN);
        }
        log.info("user: {} logged in", userDetails.getUsername());
        return toAuthResponse(userDetails);
    }

    /** Registers a customer and creates their empty cart, both in one transaction. */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        User user = userService.registerUser(request);
        cartService.createCart(user);
        UserDetails userDetails = userService.loadUserByUsername(request.getEmail().trim().toLowerCase());
        return toAuthResponse(userDetails);
    }

    private AuthResponse toAuthResponse(UserDetails userDetails) {
        return new AuthResponse(jwtService.generateToken(userDetails), TOKEN_TYPE, jwtService.getExpirationSeconds());
    }
}
