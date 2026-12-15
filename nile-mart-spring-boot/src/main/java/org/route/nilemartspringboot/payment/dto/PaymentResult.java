package org.route.nilemartspringboot.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** What a payment provider answered to a charge. */
@Getter
@AllArgsConstructor
public class PaymentResult {
    private final boolean successful;
    private final String providerReference;
    private final String failureReason;

    public static PaymentResult success(String providerReference) {
        return new PaymentResult(true, providerReference, null);
    }

    public static PaymentResult failure(String providerReference, String failureReason) {
        return new PaymentResult(false, providerReference, failureReason);
    }
}
