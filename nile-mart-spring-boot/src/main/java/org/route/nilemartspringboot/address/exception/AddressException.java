package org.route.nilemartspringboot.address.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AddressException extends RuntimeException {

    private final HttpStatus httpStatus;

    public AddressException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }
}
