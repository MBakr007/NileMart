package org.route.nilemartspringboot.cart.dto;

import lombok.Data;
import org.route.nilemartspringboot.product.dto.ProductResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CartItemResponse {
    private ProductResponse product;
    private Integer quantity;
    private LocalDateTime addedAt;
    private BigDecimal lineTotal;
}
