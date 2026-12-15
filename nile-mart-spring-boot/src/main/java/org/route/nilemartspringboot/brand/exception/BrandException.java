package org.route.nilemartspringboot.brand.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BrandException extends RuntimeException {

    private final HttpStatus httpStatus;

    public BrandException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }
}
