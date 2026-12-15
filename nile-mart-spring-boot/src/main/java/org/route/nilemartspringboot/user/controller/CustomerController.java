package org.route.nilemartspringboot.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.route.nilemartspringboot.common.security.CurrentUserService;
import org.route.nilemartspringboot.user.dto.UpdateProfileRequest;
import org.route.nilemartspringboot.user.dto.UserResponse;
import org.route.nilemartspringboot.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The logged-in customer's own profile. The customer always comes from the token. */
@RestController
@RequestMapping("/api/v1/me")
@PreAuthorize("hasRole('CUSTOMER')")
@Tag(name = "Profile", description = "View and change your own profile")
@ApiResponse(responseCode = "401", description = "Missing, invalid or expired token", content = @Content)
@ApiResponse(responseCode = "403", description = "Not a customer", content = @Content)
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
public class CustomerController {

    private final UserService userService;
    private final CurrentUserService currentUserService;

    public CustomerController(UserService userService, CurrentUserService currentUserService) {
        this.userService = userService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Get my profile")
    @ApiResponse(responseCode = "200", description = "Profile found")
    @GetMapping
    public ResponseEntity<UserResponse> getProfile() {
        return ResponseEntity.ok(userService.getProfile(currentUserService.getCurrentCustomerId()));
    }

    @Operation(summary = "Change my profile",
            description = "Name and phone only; a field that is not sent is kept. The email cannot be changed.")
    @ApiResponse(responseCode = "200", description = "Profile changed")
    @ApiResponse(responseCode = "400", description = "Invalid body", content = @Content)
    @PatchMapping
    public ResponseEntity<UserResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(currentUserService.getCurrentCustomerId(), request));
    }
}
