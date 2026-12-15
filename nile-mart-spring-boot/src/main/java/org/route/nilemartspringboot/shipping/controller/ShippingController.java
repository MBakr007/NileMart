package org.route.nilemartspringboot.shipping.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.PositiveOrZero;
import org.route.nilemartspringboot.shipping.dto.ShippingQuoteResponse;
import org.route.nilemartspringboot.shipping.enums.Governorate;
import org.route.nilemartspringboot.shipping.service.ShippingService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/shipping")
@Validated
@SecurityRequirements
@Tag(name = "Shipping", description = "Shipping fees and delivery dates")
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
public class ShippingController {

    private final ShippingService shippingService;

    public ShippingController(ShippingService shippingService) {
        this.shippingService = shippingService;
    }

    @Operation(summary = "Get a shipping quote",
            description = "The fee and estimated delivery date for a governorate and an amount (excluding VAT). "
                    + "Fridays are not business days.")
    @ApiResponse(responseCode = "200", description = "Shipping quote")
    @ApiResponse(responseCode = "400", description = "Unknown governorate or negative amount", content = @Content)
    @GetMapping("/quote")
    public ResponseEntity<ShippingQuoteResponse> quote(
            @Parameter(description = "Delivery governorate", example = "ASWAN")
            @RequestParam Governorate governorate,
            @Parameter(description = "Amount in EGP, excluding VAT", example = "3200")
            @RequestParam @PositiveOrZero BigDecimal amount) {
        return ResponseEntity.ok(shippingService.quoteResponse(governorate, amount));
    }
}
