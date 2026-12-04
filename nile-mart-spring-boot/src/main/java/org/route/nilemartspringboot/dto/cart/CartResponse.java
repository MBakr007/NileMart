package org.route.nilemartspringboot.dto.cart;

import lombok.Data;
import org.route.nilemartspringboot.dto.user.UserResponse;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CartResponse {
    private Integer id;
    private UserResponse user;
    private List<CartItemResponse> cartItems;
    private BigDecimal totalPrice;
}
