package org.route.nilemartspringboot.brand.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.route.nilemartspringboot.brand.dto.AddBrandRequest;
import org.route.nilemartspringboot.brand.dto.BrandResponse;
import org.route.nilemartspringboot.brand.dto.BrandStatusRequest;
import org.route.nilemartspringboot.brand.service.BrandService;
import org.route.nilemartspringboot.common.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/brands")
@Tag(name = "Brands", description = "List brands; admins add and deactivate them")
@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
public class BrandController {

    private final BrandService brandService;

    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @Operation(summary = "Get the active brands", description = "Public: no token needed. Sorted by name.")
    @ApiResponse(responseCode = "200", description = "Active brands")
    @GetMapping
    public ResponseEntity<List<BrandResponse>> getActiveBrands() {
        return ResponseEntity.ok(brandService.getActiveBrands());
    }

    @Operation(summary = "Add a brand", description = "Admin only. The new brand is active.")
    @ApiResponse(responseCode = "201", description = "Brand created")
    @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content)
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired token", content = @Content)
    @ApiResponse(responseCode = "403", description = "Not an admin", content = @Content)
    @ApiResponse(responseCode = "409", description = "Name or slug already used",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<BrandResponse> addBrand(@Valid @RequestBody AddBrandRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(brandService.addBrand(request));
    }

    @Operation(summary = "Activate or deactivate a brand",
            description = "Admin only. The products of an inactive brand cannot be added to a cart or ordered.")
    @ApiResponse(responseCode = "200", description = "Status changed")
    @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content)
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired token", content = @Content)
    @ApiResponse(responseCode = "403", description = "Not an admin", content = @Content)
    @ApiResponse(responseCode = "404", description = "Brand not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<BrandResponse> updateStatus(
            @Parameter(description = "Brand id", example = "1") @PathVariable Integer id,
            @Valid @RequestBody BrandStatusRequest request) {
        return ResponseEntity.ok(brandService.updateStatus(id, request.getActive()));
    }
}
