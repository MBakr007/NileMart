package org.route.nilemartspringboot.dto.cart;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CartItemRequest {
    @NotNull
    @Positive
    private Integer customerId;
    @NotNull
    @Positive
    private Integer productId;
    @NotNull
    @Positive
    private Integer quantity;
}
