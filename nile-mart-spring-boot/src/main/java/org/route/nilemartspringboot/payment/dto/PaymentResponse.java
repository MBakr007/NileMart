package org.route.nilemartspringboot.payment.dto;

import lombok.Data;
import org.route.nilemartspringboot.payment.enums.PaymentMethod;
import org.route.nilemartspringboot.payment.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
public class PaymentResponse {
    private PaymentMethod method;
    private PaymentStatus status;
    private BigDecimal amount;
    private Integer attempts;
    private BigDecimal refundedAmount;
    private String failureReason;
    private OffsetDateTime paidAt;
}
