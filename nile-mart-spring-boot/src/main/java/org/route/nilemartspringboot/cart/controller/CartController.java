package org.route.nilemartspringboot.cart.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.route.nilemartspringboot.cart.dto.CartItemRequest;
import org.route.nilemartspringboot.cart.dto.CartResponse;
import org.route.nilemartspringboot.cart.dto.UpdateCartItemRequest;
import org.route.nilemartspringboot.cart.service.CartService;
import org.route.nilemartspringboot.common.dto.ErrorResponse;
import org.route.nilemartspringboot.common.security.CurrentUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The customer's own cart. The customer always comes from the token, never from the request.
 */
@RestController
@RequestMapping("/api/v1/cart")
@PreAuthorize("hasRole('CUSTOMER')")
@Tag(name = "Cart", description = "View your cart and add, change or remove its items")
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
@ApiResponse(responseCode = "401", description = "Missing, invalid or expired token", content = @Content)
@ApiResponse(responseCode = "403", description = "Not a customer", content = @Content)
public class CartController {

    private final CartService cartService;
    private final CurrentUserService currentUserService;

    public CartController(CartService cartService, CurrentUserService currentUserService) {
        this.cartService = cartService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Get my cart", description = "Lines and subtotal at the current prices, excluding VAT "
            + "and shipping.")
    @ApiResponse(responseCode = "200", description = "Cart found")
    @GetMapping
    public ResponseEntity<CartResponse> getCart() {
        return ResponseEntity.ok(cartService.getCart(currentUserService.getCurrentCustomerId()));
    }

    @Operation(summary = "Add a product to my cart",
            description = "If the product is already in the cart, its quantity is increased.")
    @ApiResponse(responseCode = "200", description = "Item added, returns the updated cart")
    @ApiResponse(responseCode = "400", description = "Invalid body", content = @Content)
    @ApiResponse(responseCode = "404", description = "Product not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Product unavailable or out of stock, quantity above the "
            + "limit (\"Only 4 units available\"), or the cart is full",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(@Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(cartService.addItem(currentUserService.getCurrentCustomerId(), request));
    }

    @Operation(summary = "Change the quantity of a product in my cart", description = "A quantity of 0 removes it.")
    @ApiResponse(responseCode = "200", description = "Quantity changed, returns the updated cart")
    @ApiResponse(responseCode = "400", description = "Invalid body", content = @Content)
    @ApiResponse(responseCode = "404", description = "Product not in the cart",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Product unavailable or out of stock, or quantity above the "
            + "limit (\"Only 4 units available\")",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping("/items/{productId}")
    public ResponseEntity<CartResponse> updateItem(
            @Parameter(description = "Product id", example = "15") @PathVariable Integer productId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        return ResponseEntity.ok(cartService.updateItem(currentUserService.getCurrentCustomerId(), productId, request));
    }

    @Operation(summary = "Remove a product from my cart")
    @ApiResponse(responseCode = "200", description = "Item removed, returns the updated cart")
    @ApiResponse(responseCode = "404", description = "Product not in the cart",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartResponse> removeItem(
            @Parameter(description = "Product id", example = "15") @PathVariable Integer productId) {
        return ResponseEntity.ok(cartService.removeItem(currentUserService.getCurrentCustomerId(), productId));
    }
}
