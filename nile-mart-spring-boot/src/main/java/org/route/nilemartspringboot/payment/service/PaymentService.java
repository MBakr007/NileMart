package org.route.nilemartspringboot.payment.service;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.order.enums.OrderStatus;
import org.route.nilemartspringboot.order.exception.OrderException;
import org.route.nilemartspringboot.order.model.Order;
import org.route.nilemartspringboot.order.service.OrderService;
import org.route.nilemartspringboot.payment.dto.PayOrderRequest;
import org.route.nilemartspringboot.payment.dto.PaymentResponse;
import org.route.nilemartspringboot.payment.dto.PaymentResult;
import org.route.nilemartspringboot.payment.enums.PaymentMethod;
import org.route.nilemartspringboot.payment.enums.PaymentStatus;
import org.route.nilemartspringboot.payment.exception.PaymentException;
import org.route.nilemartspringboot.payment.gateway.PaymentGateway;
import org.route.nilemartspringboot.payment.mapper.PaymentMapper;
import org.route.nilemartspringboot.payment.model.Payment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * Online payments of orders. The payment itself is created as PENDING when the order is placed; a cash-on-delivery
 * payment becomes PAID when the order is delivered (see {@link OrderService#markDelivered}).
 */
@Service
@Slf4j
public class PaymentService {

    private static final ZoneId CAIRO = ZoneId.of("Africa/Cairo");

    private final OrderService orderService;
    private final PaymentGateway cardPaymentGateway;
    private final PaymentMapper paymentMapper;

    public PaymentService(OrderService orderService,
                          PaymentGateway cardPaymentGateway,
                          PaymentMapper paymentMapper) {
        this.orderService = orderService;
        this.cardPaymentGateway = cardPaymentGateway;
        this.paymentMapper = paymentMapper;
    }

    /**
     * Pays one of the customer's own card orders. A successful payment sets the payment to PAID and the order to
     * CONFIRMED in one transaction. A failed payment is saved as FAILED with its reason, and the order stays
     * PENDING_PAYMENT so the customer can try again.
     *
     * @return the payment after the attempt
     * @throws OrderException   404 if the order does not exist or belongs to another customer
     * @throws PaymentException 409 if the order is already paid, is not a card order, or is no longer
     *                          PENDING_PAYMENT
     */
    @Transactional
    public PaymentResponse pay(Integer customerId, Integer orderId, PayOrderRequest request) {
        log.info("start paying order {} by customer with id: {}", orderId, customerId);
        Order order = orderService.findOwnedOrder(customerId, orderId);
        Payment payment = order.getPayment();
        checkCanPay(order, payment);

        PaymentResult result = cardPaymentGateway.charge(payment.getAmount(), request.getCardToken());
        payment.setAttempts(payment.getAttempts() + 1);
        payment.setProviderReference(result.getProviderReference());
        if (result.isSuccessful()) {
            payment.setStatus(PaymentStatus.PAID);
            payment.setFailureReason(null);
            payment.setPaidAt(OffsetDateTime.now(CAIRO));
            // the system confirms the order, not the customer
            orderService.transition(order, OrderStatus.CONFIRMED, null);
            log.info("ORDER_EVENT paid: order {}, amount {}, reference {}", order.getId(), payment.getAmount(),
                    payment.getProviderReference());
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(result.getFailureReason());
            log.warn("payment of order {} failed (attempt {}): {}", order.getId(), payment.getAttempts(),
                    result.getFailureReason());
        }
        return paymentMapper.toPaymentResponse(payment);
    }

    /**
     * Finds the payment of one of the customer's own orders.
     *
     * @throws OrderException 404 if the order does not exist or belongs to another customer
     */
    public PaymentResponse getPayment(Integer customerId, Integer orderId) {
        log.info("start getting payment of order {} for customer with id: {}", orderId, customerId);
        return paymentMapper.toPaymentResponse(orderService.findOwnedOrder(customerId, orderId).getPayment());
    }

    private void checkCanPay(Order order, Payment payment) {
        if (payment.getStatus() == PaymentStatus.PAID) {
            throw new PaymentException("This order is already paid", HttpStatus.CONFLICT);
        }
        if (payment.getMethod() != PaymentMethod.CARD) {
            throw new PaymentException("This order is paid by " + payment.getMethod() + ", not by card",
                    HttpStatus.CONFLICT);
        }
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new PaymentException("Card payments can be made only while the order is PENDING_PAYMENT, "
                    + "this order is " + order.getStatus(), HttpStatus.CONFLICT);
        }
    }
}
