package org.route.nilemartspringboot.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.route.nilemartspringboot.shipping.dto.ShippingQuote;

import java.math.BigDecimal;

/**
 * Every amount of an order's price, calculated by PricingService and rounded to 2 decimals.
 */
@Getter
@AllArgsConstructor
public class PriceBreakdown {
    private final BigDecimal subtotal;
    private final BigDecimal discount;
    private final BigDecimal taxableAmount;
    private final BigDecimal vatAmount;
    private final BigDecimal shippingFee;
    private final BigDecimal codFee;
    private final BigDecimal total;
    private final ShippingQuote shipping;
}
