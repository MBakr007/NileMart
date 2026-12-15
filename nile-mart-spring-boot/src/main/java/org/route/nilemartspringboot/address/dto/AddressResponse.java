package org.route.nilemartspringboot.address.dto;

import lombok.Data;
import org.route.nilemartspringboot.shipping.enums.Governorate;

@Data
public class AddressResponse {
    private Integer id;
    private String label;
    private String recipientName;
    private String recipientPhone;
    private Governorate governorate;
    private String city;
    private String street;
    private String building;
    private String floor;
    private String apartment;
    private String notes;
    private Boolean isDefault;
}
