package org.route.nilemartspringboot.order.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.route.nilemartspringboot.address.model.Address;
import org.route.nilemartspringboot.cart.model.CartItem;
import org.route.nilemartspringboot.order.dto.OrderDetailsResponse;
import org.route.nilemartspringboot.order.dto.OrderLineResponse;
import org.route.nilemartspringboot.order.dto.OrderSummaryResponse;
import org.route.nilemartspringboot.order.dto.PriceBreakdown;
import org.route.nilemartspringboot.order.dto.PriceBreakdownResponse;
import org.route.nilemartspringboot.order.dto.ShippingAddressResponse;
import org.route.nilemartspringboot.order.model.Order;
import org.route.nilemartspringboot.order.model.OrderItem;
import org.route.nilemartspringboot.order.model.ShippingAddress;
import org.route.nilemartspringboot.payment.mapper.PaymentMapper;

/** Copies fields between orders and their DTOs. Every amount is calculated in the services, never here. */
@Mapper(componentModel = "spring", uses = PaymentMapper.class)
public interface OrderMapper {

    OrderSummaryResponse toOrderSummaryResponse(Order order);

    // "price" collects the money fields of the order, "." passes the whole order to toPriceBreakdownResponse
    @Mapping(target = "price", source = ".")
    OrderDetailsResponse toOrderDetailsResponse(Order order);

    PriceBreakdownResponse toPriceBreakdownResponse(Order order);

    PriceBreakdownResponse toPriceBreakdownResponse(PriceBreakdown breakdown);

    @Mapping(target = "productId", source = "product.id")
    OrderLineResponse toOrderLineResponse(OrderItem item);

    // a cart line shown in the checkout preview; the service sets the line total at the current price
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "unitPrice", source = "product.price")
    @Mapping(target = "lineTotal", ignore = true)
    OrderLineResponse toOrderLineResponse(CartItem item);

    ShippingAddressResponse toShippingAddressResponse(ShippingAddress address);

    /** Copies the customer's address into the order, so later address changes never affect it. */
    ShippingAddress toShippingAddress(Address address);

    ShippingAddressResponse toShippingAddressResponse(Address address);
}
