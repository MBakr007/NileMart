package org.route.nilemartspringboot.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.route.nilemartspringboot.dto.ErrorResponse;
import org.route.nilemartspringboot.dto.cart.CartItemRequest;
import org.route.nilemartspringboot.dto.cart.CartResponse;
import org.route.nilemartspringboot.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for a customer's cart.
 */
@RestController
@RequestMapping("/api/v1/carts")
@Tag(name = "Carts", description = "View a cart and add or remove its items")
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
@ApiResponse(responseCode = "404", description = "Customer, cart or product not found",
        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @Operation(summary = "Get the cart of a customer")
    @ApiResponse(responseCode = "200", description = "Cart found")
    @GetMapping("/{customerId}")
    public ResponseEntity<CartResponse> getCart(
            @Parameter(description = "Customer id", example = "1")
            @PathVariable Integer customerId) {
        return ResponseEntity.ok(cartService.getCart(customerId));
    }

    @Operation(summary = "Create an empty cart for a customer")
    @ApiResponse(responseCode = "201", description = "Cart created")
    @ApiResponse(responseCode = "409", description = "The customer already has a cart",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/{customerId}")
    public ResponseEntity<CartResponse> createCart(
            @Parameter(description = "Customer id", example = "1")
            @PathVariable Integer customerId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cartService.createCart(customerId));
    }

    @Operation(summary = "Add a product to a cart",
            description = "Creates the cart if the customer has none. If the product is already in the cart, "
                    + "its quantity is increased.")
    @ApiResponse(responseCode = "200", description = "Item added, returns the updated cart")
    @ApiResponse(responseCode = "400", description = "Invalid body, inactive product, not enough stock "
            + "or quantity above the store maximum", content = @Content)
    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(@Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(cartService.addItem(request));
    }

    @Operation(summary = "Remove a product from a cart")
    @ApiResponse(responseCode = "200", description = "Item removed, returns the updated cart")
    @DeleteMapping("/{customerId}/items/{productId}")
    public ResponseEntity<CartResponse> removeItem(
            @Parameter(description = "Customer id", example = "1")
            @PathVariable Integer customerId,
            @Parameter(description = "Product id", example = "1")
            @PathVariable Integer productId) {
        return ResponseEntity.ok(cartService.removeItem(customerId, productId));
    }
}
