package org.route.nilemartspringboot.payment.gateway;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.payment.dto.PaymentResult;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * A simulated card provider. The result depends only on the token:
 * <ul>
 *     <li>{@code tok_success}: succeeds</li>
 *     <li>{@code tok_declined}: fails with "Card declined"</li>
 *     <li>{@code tok_insufficient_funds}: fails with "Insufficient funds"</li>
 *     <li>{@code tok_timeout}: waits 5 seconds, then fails with "Provider timeout"</li>
 * </ul>
 * Any other token is declined, as a real provider would decline a token it does not know.
 */
@Component
@Primary
@Slf4j
public class SimulatedCardPaymentGateway implements PaymentGateway {

    private static final long TIMEOUT_MILLIS = 5_000;

    @Override
    public PaymentResult charge(BigDecimal amount, String token) {
        String reference = newReference();
        log.info("simulated card provider: charging {} EGP with token {}, reference {}", amount, token, reference);
        return switch (token) {
            case "tok_success" -> PaymentResult.success(reference);
            case "tok_insufficient_funds" -> PaymentResult.failure(reference, "Insufficient funds");
            case "tok_timeout" -> {
                waitForTimeout();
                yield PaymentResult.failure(reference, "Provider timeout");
            }
            default -> PaymentResult.failure(reference, "Card declined");
        };
    }

    /** SIM- followed by 12 upper-case characters. */
    private static String newReference() {
        return "SIM-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    private static void waitForTimeout() {
        try {
            Thread.sleep(TIMEOUT_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
