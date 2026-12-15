package org.route.nilemartspringboot.order.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderLineResponse {
    private Integer productId;
    private String productName;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal lineTotal;
}
