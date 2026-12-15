package org.route.nilemartspringboot.order.dto;

import lombok.Data;
import org.route.nilemartspringboot.order.enums.CancelReason;
import org.route.nilemartspringboot.order.enums.OrderStatus;
import org.route.nilemartspringboot.payment.dto.PaymentResponse;
import org.route.nilemartspringboot.payment.enums.PaymentMethod;

import java.time.OffsetDateTime;
import java.util.List;

@Data
public class OrderDetailsResponse {
    private Integer id;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private ShippingAddressResponse shippingAddress;
    private List<OrderLineResponse> items;
    private PriceBreakdownResponse price;
    private PaymentResponse payment;
    private String customerNotes;
    private String trackingNumber;
    private OffsetDateTime placedAt;
    private OffsetDateTime confirmedAt;
    private OffsetDateTime shippedAt;
    private OffsetDateTime deliveredAt;
    private OffsetDateTime cancelledAt;
    private CancelReason cancelReason;
    private String cancelComment;
}
