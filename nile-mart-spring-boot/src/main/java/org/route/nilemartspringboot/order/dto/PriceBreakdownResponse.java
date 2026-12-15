package org.route.nilemartspringboot.order.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PriceBreakdownResponse {
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal taxableAmount;
    private BigDecimal vatAmount;
    private BigDecimal shippingFee;
    private BigDecimal codFee;
    private BigDecimal total;
}
