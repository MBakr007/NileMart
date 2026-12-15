package org.route.nilemartspringboot.order.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * A checkout, order or shipping rule that was broken. Most are 409 (conflict with a business rule);
 * an order that is not found, or belongs to someone else, is 404.
 */
@Getter
public class OrderException extends RuntimeException {

    private final HttpStatus httpStatus;

    public OrderException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }
}
