package org.route.nilemartspringboot.order.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.route.nilemartspringboot.shipping.enums.Governorate;

/**
 * A copy of the customer's address, stored in the orders table when the order is placed.
 * Editing or deleting the address later never changes an order that was already placed.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class ShippingAddress {
    @Column(name = "ship_recipient_name", nullable = false, length = 100)
    private String recipientName;

    @Column(name = "ship_recipient_phone", nullable = false, length = 11)
    private String recipientPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "ship_governorate", nullable = false, length = 20)
    private Governorate governorate;

    @Column(name = "ship_city", nullable = false, length = 50)
    private String city;

    @Column(name = "ship_street", nullable = false, length = 150)
    private String street;

    @Column(name = "ship_building", nullable = false, length = 20)
    private String building;

    @Column(name = "ship_floor", length = 10)
    private String floor;

    @Column(name = "ship_apartment", length = 10)
    private String apartment;

    @Column(name = "ship_notes", length = 200)
    private String notes;
}
