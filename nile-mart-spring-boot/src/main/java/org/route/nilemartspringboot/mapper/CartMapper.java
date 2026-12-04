package org.route.nilemartspringboot.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.route.nilemartspringboot.dto.cart.CartItemResponse;
import org.route.nilemartspringboot.dto.cart.CartResponse;
import org.route.nilemartspringboot.dto.user.UserResponse;
import org.route.nilemartspringboot.mapper.product.ProductMapper;
import org.route.nilemartspringboot.model.Cart;
import org.route.nilemartspringboot.model.CartItem;
import org.route.nilemartspringboot.model.User;

@Mapper(componentModel = "spring", uses = ProductMapper.class)
public interface CartMapper {

    // the total price is calculated by CartService
    @Mapping(target = "totalPrice", ignore = true)
    CartResponse toCartResponse(Cart cart);

    CartItemResponse toCartItemResponse(CartItem cartItem);

    UserResponse toUserResponse(User user);
}
