package org.route.nilemartspringboot.order.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.route.nilemartspringboot.common.dto.ErrorResponse;
import org.route.nilemartspringboot.common.security.CurrentUserService;
import org.route.nilemartspringboot.order.dto.CancelOrderRequest;
import org.route.nilemartspringboot.order.dto.CheckoutRequest;
import org.route.nilemartspringboot.order.dto.OrderDetailsResponse;
import org.route.nilemartspringboot.order.dto.OrderSummaryResponse;
import org.route.nilemartspringboot.order.enums.OrderStatus;
import org.route.nilemartspringboot.order.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * The customer's own orders. The customer always comes from the token, never from the request, so a
 * customer can only reach their own orders; another customer's order returns 404.
 */
@RestController
@RequestMapping("/api/v1/orders")
@Validated
@PreAuthorize("hasRole('CUSTOMER')")
@Tag(name = "Orders", description = "Place, list, view and cancel your own orders")
@ApiResponse(responseCode = "401", description = "Missing, invalid or expired token", content = @Content)
@ApiResponse(responseCode = "403", description = "Not a customer", content = @Content)
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
public class OrderController {

    private final OrderService orderService;
    private final CurrentUserService currentUserService;

    public OrderController(OrderService orderService, CurrentUserService currentUserService) {
        this.orderService = orderService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Place an order",
            description = "Orders every line of the cart, reduces the stock and empties the cart. "
                    + "Cash on delivery starts as CONFIRMED, card as PENDING_PAYMENT.")
    @ApiResponse(responseCode = "201", description = "Order placed")
    @ApiResponse(responseCode = "400", description = "Invalid body", content = @Content)
    @ApiResponse(responseCode = "404", description = "Address not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Empty cart, unavailable or out-of-stock product, "
            + "or cash on delivery above its limit",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<OrderDetailsResponse> placeOrder(@Valid @RequestBody CheckoutRequest request) {
        OrderDetailsResponse order = orderService.placeOrder(currentUserService.getCurrentCustomerId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @Operation(summary = "Get my orders", description = "Newest first. A size above 100 is reduced to 100.")
    @ApiResponse(responseCode = "200", description = "Page of orders")
    @ApiResponse(responseCode = "400", description = "Invalid request parameter", content = @Content)
    @GetMapping
    public ResponseEntity<Page<OrderSummaryResponse>> getMyOrders(
            @Parameter(description = "Status to filter by, every status if not sent")
            @RequestParam(required = false) OrderStatus status,
            @Parameter(description = "Page number, starting from zero", example = "0")
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Orders per page", example = "20")
            @RequestParam(defaultValue = "20") @Min(1) int size) {
        return ResponseEntity.ok(orderService.getMyOrders(currentUserService.getCurrentCustomerId(), status, page, size));
    }

    @Operation(summary = "Get one of my orders", description = "Items, price breakdown and payment.")
    @ApiResponse(responseCode = "200", description = "Order found")
    @ApiResponse(responseCode = "404", description = "Order not found, or not yours",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailsResponse> getMyOrder(
            @Parameter(description = "Order id", example = "42")
            @PathVariable Integer id) {
        return ResponseEntity.ok(orderService.getMyOrder(currentUserService.getCurrentCustomerId(), id));
    }

    @Operation(summary = "Cancel one of my orders",
            description = "Allowed while the order is PENDING_PAYMENT or CONFIRMED. Restores the stock and "
                    + "refunds a paid payment.")
    @ApiResponse(responseCode = "200", description = "Order cancelled")
    @ApiResponse(responseCode = "400", description = "Invalid body, or OTHER without a comment", content = @Content)
    @ApiResponse(responseCode = "404", description = "Order not found, or not yours",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "The order can no longer be cancelled",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderDetailsResponse> cancelMyOrder(
            @Parameter(description = "Order id", example = "42")
            @PathVariable Integer id,
            @Valid @RequestBody CancelOrderRequest request) {
        return ResponseEntity.ok(orderService.cancelByCustomer(currentUserService.getCurrentCustomerId(),
                id, request));
    }
}
