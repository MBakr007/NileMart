package org.route.nilemartspringboot.order.service;

import org.route.nilemartspringboot.common.properties.StoreProperties;
import org.route.nilemartspringboot.order.dto.PriceBreakdown;
import org.route.nilemartspringboot.payment.enums.PaymentMethod;
import org.route.nilemartspringboot.shipping.dto.ShippingQuote;
import org.route.nilemartspringboot.shipping.enums.Governorate;
import org.route.nilemartspringboot.shipping.service.ShippingService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * The order price calculation. Every step is rounded once to 2 decimals with HALF_UP:
 * <pre>
 * taxable  = subtotal - discount
 * VAT      = taxable x 14%
 * shipping = zone fee, or 0 when free shipping applies
 * COD fee  = 20 for cash on delivery, otherwise 0
 * total    = taxable + VAT + shipping + COD fee
 * </pre>
 */
@Service
public class PricingService {

    private final ShippingService shippingService;
    private final StoreProperties storeProperties;

    public PricingService(ShippingService shippingService, StoreProperties storeProperties) {
        this.shippingService = shippingService;
        this.storeProperties = storeProperties;
    }

    /**
     * Calculates the full price of an order.
     *
     * @param subtotal      the sum of unit price x quantity over every line, excluding VAT
     * @param discount      the coupon discount, 0 when there is no coupon
     * @param governorate   the delivery governorate
     * @param paymentMethod the payment method, which decides the COD fee
     * @return every amount of the breakdown, rounded to 2 decimals
     */
    public PriceBreakdown calculate(BigDecimal subtotal, BigDecimal discount, Governorate governorate,
                                    PaymentMethod paymentMethod) {
        BigDecimal roundedSubtotal = round(subtotal);
        BigDecimal roundedDiscount = round(discount);
        BigDecimal taxable = roundedSubtotal.subtract(roundedDiscount);
        BigDecimal vat = round(taxable.multiply(storeProperties.getVatRate()));
        ShippingQuote shipping = shippingService.quote(governorate, taxable);
        BigDecimal codFee = paymentMethod == PaymentMethod.CASH_ON_DELIVERY
                ? round(storeProperties.getCodFee())
                : round(BigDecimal.ZERO);
        BigDecimal total = taxable.add(vat).add(shipping.getFee()).add(codFee);
        return new PriceBreakdown(roundedSubtotal, roundedDiscount, taxable, vat, shipping.getFee(), codFee, total,
                shipping);
    }

    private static BigDecimal round(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
