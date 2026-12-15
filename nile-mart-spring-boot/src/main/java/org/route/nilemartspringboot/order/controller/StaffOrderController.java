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
import org.route.nilemartspringboot.order.dto.OrderDetailsResponse;
import org.route.nilemartspringboot.order.dto.OrderSummaryResponse;
import org.route.nilemartspringboot.order.dto.ShipOrderRequest;
import org.route.nilemartspringboot.order.enums.OrderStatus;
import org.route.nilemartspringboot.order.service.OrderService;
import org.springframework.data.domain.Page;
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
 * Order handling for staff: warehouse users and admins see every order and move it through the lifecycle;
 * only admins can cancel. Customers get 403 here, as staff do on the customer order endpoints.
 */
@RestController
@RequestMapping("/api/v1/admin/orders")
@Validated
@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
@Tag(name = "Staff orders", description = "List, view and change the status of any order (admin and warehouse)")
@ApiResponse(responseCode = "401", description = "Missing, invalid or expired token", content = @Content)
@ApiResponse(responseCode = "403", description = "Not staff, or not allowed for this role", content = @Content)
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
public class StaffOrderController {

    private final OrderService orderService;
    private final CurrentUserService currentUserService;

    public StaffOrderController(OrderService orderService, CurrentUserService currentUserService) {
        this.orderService = orderService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Get all orders", description = "Newest first. A size above 100 is reduced to 100.")
    @ApiResponse(responseCode = "200", description = "Page of orders")
    @ApiResponse(responseCode = "400", description = "Invalid request parameter", content = @Content)
    @GetMapping
    public ResponseEntity<Page<OrderSummaryResponse>> getAllOrders(
            @Parameter(description = "Status to filter by, every status if not sent")
            @RequestParam(required = false) OrderStatus status,
            @Parameter(description = "Page number, starting from zero", example = "0")
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Orders per page", example = "20")
            @RequestParam(defaultValue = "20") @Min(1) int size) {
        return ResponseEntity.ok(orderService.getAllOrders(status, page, size));
    }

    @Operation(summary = "Get an order", description = "Items, price breakdown and payment.")
    @ApiResponse(responseCode = "200", description = "Order found")
    @ApiResponse(responseCode = "404", description = "Order not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailsResponse> getOrder(
            @Parameter(description = "Order id", example = "42") @PathVariable Integer id) {
        return ResponseEntity.ok(orderService.getOrder(id));
    }

    @Operation(summary = "Start processing an order", description = "CONFIRMED to PROCESSING: packing starts.")
    @ApiResponse(responseCode = "200", description = "Order is PROCESSING")
    @ApiResponse(responseCode = "404", description = "Order not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "The order is not CONFIRMED",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/{id}/process")
    public ResponseEntity<OrderDetailsResponse> startProcessing(
            @Parameter(description = "Order id", example = "42") @PathVariable Integer id) {
        return ResponseEntity.ok(orderService.startProcessing(currentUserService.getCurrentUserId(), id));
    }

    @Operation(summary = "Ship an order", description = "PROCESSING to SHIPPED, with the courier's tracking number.")
    @ApiResponse(responseCode = "200", description = "Order is SHIPPED")
    @ApiResponse(responseCode = "400", description = "Missing tracking number", content = @Content)
    @ApiResponse(responseCode = "404", description = "Order not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "The order is not PROCESSING",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/{id}/ship")
    public ResponseEntity<OrderDetailsResponse> ship(
            @Parameter(description = "Order id", example = "42") @PathVariable Integer id,
            @Valid @RequestBody ShipOrderRequest request) {
        return ResponseEntity.ok(orderService.ship(currentUserService.getCurrentUserId(), id,
                request.getTrackingNumber()));
    }

    @Operation(summary = "Mark an order delivered",
            description = "SHIPPED to DELIVERED: the courier confirms. A cash-on-delivery payment becomes PAID.")
    @ApiResponse(responseCode = "200", description = "Order is DELIVERED")
    @ApiResponse(responseCode = "404", description = "Order not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "The order is not SHIPPED",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/{id}/deliver")
    public ResponseEntity<OrderDetailsResponse> markDelivered(
            @Parameter(description = "Order id", example = "42") @PathVariable Integer id) {
        return ResponseEntity.ok(orderService.markDelivered(currentUserService.getCurrentUserId(), id));
    }

    @Operation(summary = "Cancel an order (admin only)",
            description = "Allowed up to PROCESSING. Restores the stock and refunds a paid payment.")
    @ApiResponse(responseCode = "200", description = "Order cancelled")
    @ApiResponse(responseCode = "400", description = "Invalid body, or OTHER without a comment", content = @Content)
    @ApiResponse(responseCode = "404", description = "Order not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "The order can no longer be cancelled",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderDetailsResponse> cancel(
            @Parameter(description = "Order id", example = "42") @PathVariable Integer id,
            @Valid @RequestBody CancelOrderRequest request) {
        return ResponseEntity.ok(orderService.cancelByAdmin(currentUserService.getCurrentUserId(), id, request));
    }
}
