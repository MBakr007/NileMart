package org.route.nilemartspringboot.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.route.nilemartspringboot.address.exception.AddressException;
import org.route.nilemartspringboot.brand.exception.BrandException;
import org.route.nilemartspringboot.cart.exception.CartException;
import org.route.nilemartspringboot.category.exception.CategoryException;
import org.route.nilemartspringboot.common.dto.ErrorResponse;
import org.route.nilemartspringboot.order.exception.OrderException;
import org.route.nilemartspringboot.payment.exception.PaymentException;
import org.route.nilemartspringboot.product.exception.ProductException;
import org.route.nilemartspringboot.user.exception.UserException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CartException.class)
    public ResponseEntity<ErrorResponse> handleException(CartException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .message(ex.getMessage())
                        .status(ex.getHttpStatus())
                        .path(request.getRequestURI())
                        .error(request.getMethod())
                        .build(),
                ex.getHttpStatus());
    }

    @ExceptionHandler(CategoryException.class)
    public ResponseEntity<ErrorResponse> handleCategoryException(CategoryException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .message(ex.getMessage())
                        .status(ex.getStatus())
                        .path(request.getRequestURI())
                        .error(request.getMethod())
                        .build(),
                ex.getStatus());
    }

    @ExceptionHandler(UserException.class)
    public ResponseEntity<ErrorResponse> handleUserException(UserException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .message(ex.getMessage())
                        .status(ex.getHttpStatus())
                        .path(request.getRequestURI())
                        .error(request.getMethod())
                        .build(),
                ex.getHttpStatus());
    }

    /** Thrown by AuthenticationManager on login: wrong email or password. Returned as 401 with the usual error body.
     * Wrong email and wrong password give the same message, so attackers cannot tell which emails exist.
     * A blocked account is checked after the password, in AuthService (403).
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex,
                                                                       HttpServletRequest request) {
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .message("Invalid email or password")
                        .status(HttpStatus.UNAUTHORIZED)
                        .path(request.getRequestURI())
                        .error(request.getMethod())
                        .build(),
                HttpStatus.UNAUTHORIZED);
    }

    /** Thrown when a @PreAuthorize check fails: the user is logged in but has the wrong role
     * or is not the owner of the data. Returned as 403 with the usual error body.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex,
                                                                     HttpServletRequest request) {
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .message("You are not allowed to perform this action")
                        .status(HttpStatus.FORBIDDEN)
                        .path(request.getRequestURI())
                        .error(request.getMethod())
                        .build(),
                HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(OrderException.class)
    public ResponseEntity<ErrorResponse> handleOrderException(OrderException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .message(ex.getMessage())
                        .status(ex.getHttpStatus())
                        .path(request.getRequestURI())
                        .error(request.getMethod())
                        .build(),
                ex.getHttpStatus());
    }

    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<ErrorResponse> handlePaymentException(PaymentException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .message(ex.getMessage())
                        .status(ex.getHttpStatus())
                        .path(request.getRequestURI())
                        .error(request.getMethod())
                        .build(),
                ex.getHttpStatus());
    }

    @ExceptionHandler(BrandException.class)
    public ResponseEntity<ErrorResponse> handleBrandException(BrandException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .message(ex.getMessage())
                        .status(ex.getHttpStatus())
                        .path(request.getRequestURI())
                        .error(request.getMethod())
                        .build(),
                ex.getHttpStatus());
    }

    @ExceptionHandler(AddressException.class)
    public ResponseEntity<ErrorResponse> handleAddressException(AddressException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .message(ex.getMessage())
                        .status(ex.getHttpStatus())
                        .path(request.getRequestURI())
                        .error(request.getMethod())
                        .build(),
                ex.getHttpStatus());
    }

    /** Two requests changed the same row (an order or a product's stock) at the same time; the later one lost. */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleOptimisticLockingFailure(OptimisticLockingFailureException ex,
                                                                        HttpServletRequest request) {
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .message("The data changed while your request was processed. Please try again.")
                        .status(HttpStatus.CONFLICT)
                        .path(request.getRequestURI())
                        .error(request.getMethod())
                        .build(),
                HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ProductException.class)
    public ResponseEntity<ErrorResponse> handleProductException(ProductException ex, HttpServletRequest request) {
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .message(ex.getMessage())
                        .status(ex.getHttpStatus())
                        .path(request.getRequestURI())
                        .error(request.getMethod())
                        .build(),
                ex.getHttpStatus());
    }

}
