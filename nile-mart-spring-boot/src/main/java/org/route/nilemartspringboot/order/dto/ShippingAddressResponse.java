package org.route.nilemartspringboot.order.dto;

import lombok.Data;
import org.route.nilemartspringboot.shipping.enums.Governorate;

@Data
public class ShippingAddressResponse {
    private String recipientName;
    private String recipientPhone;
    private Governorate governorate;
    private String city;
    private String street;
    private String building;
    private String floor;
    private String apartment;
    private String notes;
}
