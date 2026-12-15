package org.route.nilemartspringboot.order.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.route.nilemartspringboot.common.dto.ErrorResponse;
import org.route.nilemartspringboot.common.security.CurrentUserService;
import org.route.nilemartspringboot.order.dto.CheckoutPreviewResponse;
import org.route.nilemartspringboot.order.dto.CheckoutRequest;
import org.route.nilemartspringboot.order.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/checkout")
@PreAuthorize("hasRole('CUSTOMER')")
@Tag(name = "Checkout", description = "See the full price of your cart before placing the order")
@ApiResponse(responseCode = "401", description = "Missing, invalid or expired token", content = @Content)
@ApiResponse(responseCode = "403", description = "Not a customer", content = @Content)
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
public class CheckoutController {

    private final OrderService orderService;
    private final CurrentUserService currentUserService;

    public CheckoutController(OrderService orderService, CurrentUserService currentUserService) {
        this.orderService = orderService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Preview checkout",
            description = "The full price breakdown for an address and payment method, without placing anything.")
    @ApiResponse(responseCode = "200", description = "Price breakdown")
    @ApiResponse(responseCode = "400", description = "Invalid body", content = @Content)
    @ApiResponse(responseCode = "404", description = "Address not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Empty cart, unavailable or out-of-stock product, "
            + "or cash on delivery above its limit",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/preview")
    public ResponseEntity<CheckoutPreviewResponse> preview(@Valid @RequestBody CheckoutRequest request) {
        return ResponseEntity.ok(orderService.previewCheckout(currentUserService.getCurrentCustomerId(), request));
    }
}
