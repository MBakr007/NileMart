package org.route.nilemartspringboot.shipping.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.route.nilemartspringboot.shipping.model.ShippingZone;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The result of a shipping calculation, used by checkout and by the shipping quote endpoint.
 */
@Getter
@AllArgsConstructor
@Builder
public class ShippingQuote {
    private final ShippingZone zone;
    private final BigDecimal fee;
    private final LocalDate estimatedDeliveryDate;

    public boolean isFreeShipping() {
        return fee.signum() == 0;
    }
}
