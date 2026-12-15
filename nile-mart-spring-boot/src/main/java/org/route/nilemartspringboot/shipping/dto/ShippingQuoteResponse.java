package org.route.nilemartspringboot.shipping.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.route.nilemartspringboot.shipping.enums.Governorate;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShippingQuoteResponse {
    private Governorate governorate;
    private String zone;
    private BigDecimal fee;
    private boolean freeShipping;
    private int estimatedBusinessDays;
    private LocalDate estimatedDeliveryDate;
}
