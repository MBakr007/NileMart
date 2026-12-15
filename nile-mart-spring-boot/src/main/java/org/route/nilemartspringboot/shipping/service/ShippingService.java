package org.route.nilemartspringboot.shipping.service;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.common.properties.StoreProperties;
import org.route.nilemartspringboot.shipping.dto.ShippingQuote;
import org.route.nilemartspringboot.shipping.dto.ShippingQuoteResponse;
import org.route.nilemartspringboot.shipping.enums.Governorate;
import org.route.nilemartspringboot.shipping.model.ShippingZone;
import org.route.nilemartspringboot.shipping.repository.ShippingZoneRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Shipping fees and delivery dates. The fee comes from the zone of the delivery governorate, and is 0
 * when the taxable amount reaches the free-shipping threshold and the zone allows free shipping.
 */
@Service
@Slf4j
public class ShippingService {

    // every date and time in NileMart is in Cairo time, whatever the server's own time zone
    private final ZoneId CAIRO = ZoneId.of("Africa/Cairo");

    private final ShippingZoneRepository shippingZoneRepository;
    private final StoreProperties storeProperties;

    public ShippingService(ShippingZoneRepository shippingZoneRepository, StoreProperties storeProperties) {
        this.shippingZoneRepository = shippingZoneRepository;
        this.storeProperties = storeProperties;
    }

    /**
     * Calculates the shipping fee and delivery date for an order placed today.
     *
     * @param governorate   the delivery governorate
     * @param taxableAmount the subtotal after the discount, excluding VAT
     * @return the zone, the fee and the estimated delivery date
     */
    public ShippingQuote quote(Governorate governorate, BigDecimal taxableAmount) {
        ShippingZone zone = shippingZoneRepository.findByCode(governorate.getZoneCode())
                .orElseThrow(() -> new IllegalStateException("Shipping zone " + governorate.getZoneCode()
                        + " is missing from the database"));
        boolean free = zone.getFreeShippingEligible()
                && taxableAmount.compareTo(storeProperties.getFreeShippingThreshold()) >= 0;
        BigDecimal fee = free ? BigDecimal.ZERO.setScale(2) : zone.getFee().setScale(2);
        LocalDate deliveryDate = addBusinessDays(LocalDate.now(CAIRO), zone.getEstimatedBusinessDays());
        log.debug("shipping to {} ({}) for {}: fee {}, delivery {}", governorate, zone.getCode(), taxableAmount,
                fee, deliveryDate);
        return new ShippingQuote(zone, fee, deliveryDate);
    }

    public ShippingQuoteResponse quoteResponse(Governorate governorate, BigDecimal amount) {
        ShippingQuote quote = quote(governorate, amount);
        return new ShippingQuoteResponse(governorate, quote.getZone().getDisplayName(), quote.getFee(),
                quote.isFreeShipping(), quote.getZone().getEstimatedBusinessDays(), quote.getEstimatedDeliveryDate());
    }

    /**
     * Adds business days to a date. Fridays are not business days, so an order placed on Wednesday
     * with 2 business days arrives on Saturday.
     *
     * @param from         the placement date
     * @param businessDays the number of business days
     * @return the delivery date
     */
    public static LocalDate addBusinessDays(LocalDate from, int businessDays) {
        LocalDate date = from;
        int added = 0;
        while (added < businessDays) {
            date = date.plusDays(1);
            if (date.getDayOfWeek() != DayOfWeek.FRIDAY) {
                added++;
            }
        }
        return date;
    }
}
