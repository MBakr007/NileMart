package org.route.nilemartspringboot.order.dto;

import lombok.Data;
import org.route.nilemartspringboot.order.enums.OrderStatus;
import org.route.nilemartspringboot.payment.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** One row of "my orders". */
@Data
public class OrderSummaryResponse {
    private Integer id;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private BigDecimal total;
    private OffsetDateTime placedAt;
}
