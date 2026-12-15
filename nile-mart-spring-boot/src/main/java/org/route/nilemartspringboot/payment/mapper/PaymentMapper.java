package org.route.nilemartspringboot.payment.mapper;

import org.mapstruct.Mapper;
import org.route.nilemartspringboot.payment.dto.PaymentResponse;
import org.route.nilemartspringboot.payment.model.Payment;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    PaymentResponse toPaymentResponse(Payment payment);
}
