package org.route.nilemartspringboot.cart.dto;

import lombok.Data;
import org.route.nilemartspringboot.user.dto.UserResponse;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CartResponse {
    private Integer id;
    private UserResponse user;
    private List<CartItemResponse> cartItems;
    private BigDecimal totalPrice;
}
