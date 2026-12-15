package org.route.nilemartspringboot.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShipOrderRequest {
    /** The courier's tracking number, required when the order becomes SHIPPED. */
    @NotBlank
    @Size(max = 50)
    private String trackingNumber;
}
