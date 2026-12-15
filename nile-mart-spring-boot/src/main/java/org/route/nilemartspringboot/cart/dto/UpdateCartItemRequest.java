package org.route.nilemartspringboot.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCartItemRequest {
    /** The new quantity; 0 removes the line. */
    @NotNull
    @Min(0)
    private Integer quantity;
}
