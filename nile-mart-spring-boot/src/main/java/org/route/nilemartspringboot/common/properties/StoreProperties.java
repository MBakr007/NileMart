package org.route.nilemartspringboot.common.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

/** Store settings bound from the {@code store.*} properties in application.properties. */
@Getter
@Setter
@ConfigurationProperties(prefix = "store")
public class StoreProperties {
    private BigDecimal vatRate;
    private Integer maxProductQuantity;
    private Integer maxCartLines;
    private BigDecimal freeShippingThreshold;
    private BigDecimal codMaxOrderTotal;
    private BigDecimal codFee;
    private Integer maxAddresses;
}
