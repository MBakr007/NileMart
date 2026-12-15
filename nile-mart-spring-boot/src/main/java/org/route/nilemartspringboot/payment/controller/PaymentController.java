package org.route.nilemartspringboot.payment.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.route.nilemartspringboot.common.dto.ErrorResponse;
import org.route.nilemartspringboot.common.security.CurrentUserService;
import org.route.nilemartspringboot.payment.dto.PayOrderRequest;
import org.route.nilemartspringboot.payment.dto.PaymentResponse;
import org.route.nilemartspringboot.payment.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The payment of the customer's own orders. Another customer's order returns 404.
 */
@RestController
@RequestMapping("/api/v1/orders/{orderId}/payment")
@PreAuthorize("hasRole('CUSTOMER')")
@Tag(name = "Payments", description = "Pay your own card orders and check their payment (simulated provider)")
@ApiResponse(responseCode = "401", description = "Missing, invalid or expired token", content = @Content)
@ApiResponse(responseCode = "403", description = "Not a customer", content = @Content)
@ApiResponse(responseCode = "404", description = "Order not found, or not yours",
        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
public class PaymentController {

    private final PaymentService paymentService;
    private final CurrentUserService currentUserService;

    public PaymentController(PaymentService paymentService, CurrentUserService currentUserService) {
        this.paymentService = paymentService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Pay a card order",
            description = "Simulated tokens: tok_success, tok_declined, tok_insufficient_funds, tok_timeout "
                    + "(waits 5 seconds). A successful payment confirms the order. A failed one is returned with "
                    + "status FAILED and its reason, and can be tried again.")
    @ApiResponse(responseCode = "200", description = "Payment attempted; check its status")
    @ApiResponse(responseCode = "400", description = "Missing card token", content = @Content)
    @ApiResponse(responseCode = "409", description = "Already paid, not a card order, or no longer PENDING_PAYMENT",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<PaymentResponse> pay(
            @Parameter(description = "Order id", example = "42") @PathVariable Integer orderId,
            @Valid @RequestBody PayOrderRequest request) {
        return ResponseEntity.ok(paymentService.pay(currentUserService.getCurrentCustomerId(), orderId, request));
    }

    @Operation(summary = "Get the payment of an order", description = "Status, attempts and refunded amount.")
    @ApiResponse(responseCode = "200", description = "Payment found")
    @GetMapping
    public ResponseEntity<PaymentResponse> getPayment(
            @Parameter(description = "Order id", example = "42") @PathVariable Integer orderId) {
        return ResponseEntity.ok(paymentService.getPayment(currentUserService.getCurrentCustomerId(), orderId));
    }
}
