package org.route.nilemartspringboot.cart.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.route.nilemartspringboot.cart.dto.CartItemResponse;
import org.route.nilemartspringboot.cart.dto.CartResponse;
import org.route.nilemartspringboot.cart.model.Cart;
import org.route.nilemartspringboot.cart.model.CartItem;
import org.route.nilemartspringboot.product.mapper.ProductMapper;
import org.route.nilemartspringboot.user.dto.UserResponse;
import org.route.nilemartspringboot.user.model.User;

@Mapper(componentModel = "spring", uses = ProductMapper.class)
public interface CartMapper {

    // the lines and the total price are priced at the current product prices by CartService
    @Mapping(target = "cartItems", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    CartResponse toCartResponse(Cart cart);

    @Mapping(target = "lineTotal", ignore = true)
    CartItemResponse toCartItemResponse(CartItem cartItem);

    UserResponse toUserResponse(User user);
}
