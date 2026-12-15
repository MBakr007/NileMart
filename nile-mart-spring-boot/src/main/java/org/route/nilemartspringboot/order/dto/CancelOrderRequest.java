package org.route.nilemartspringboot.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.route.nilemartspringboot.order.enums.CancelReason;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CancelOrderRequest {
    @NotNull
    private CancelReason reason;

    /** Required when the reason is OTHER. */
    @Size(max = 300)
    private String comment;
}
