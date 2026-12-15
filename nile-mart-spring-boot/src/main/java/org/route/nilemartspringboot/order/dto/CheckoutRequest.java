package org.route.nilemartspringboot.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.route.nilemartspringboot.payment.enums.PaymentMethod;

/**
 * The body of both the checkout preview and place order: the same choices, so the preview shows
 * exactly what placing the order would charge.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutRequest {
    @NotNull
    @Positive
    private Integer addressId;

    @NotNull
    private PaymentMethod paymentMethod;

    @Size(max = 300)
    private String notes;
}
