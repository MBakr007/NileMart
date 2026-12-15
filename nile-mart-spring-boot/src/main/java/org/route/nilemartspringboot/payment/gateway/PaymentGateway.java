package org.route.nilemartspringboot.payment.gateway;

import org.route.nilemartspringboot.payment.dto.PaymentResult;

import java.math.BigDecimal;

/**
 * A payment provider. Each payment method has its own implementation, chosen with {@code @Qualifier},
 * so the simulated provider can be replaced by a real one without changing the order code.
 */
public interface PaymentGateway {

    /**
     * Charges an amount.
     *
     * @param amount the amount in EGP
     * @param token  the token the client got from the provider; NileMart never sees card numbers
     * @return whether the charge succeeded, the provider's reference and, on failure, the reason
     */
    PaymentResult charge(BigDecimal amount, String token);
}
