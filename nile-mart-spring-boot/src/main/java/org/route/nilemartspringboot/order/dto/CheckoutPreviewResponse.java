package org.route.nilemartspringboot.order.dto;

import lombok.Data;
import org.route.nilemartspringboot.payment.enums.PaymentMethod;

import java.time.LocalDate;
import java.util.List;

@Data
public class CheckoutPreviewResponse {
    private List<OrderLineResponse> items;
    private PaymentMethod paymentMethod;
    private ShippingAddressResponse shippingAddress;
    private PriceBreakdownResponse price;
    private String shippingZone;
    private LocalDate estimatedDeliveryDate;
}
