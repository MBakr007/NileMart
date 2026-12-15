package org.route.nilemartspringboot.cart.repository;

import org.route.nilemartspringboot.cart.model.Cart;
import org.route.nilemartspringboot.cart.model.CartItem;

public interface CartDao {

    Cart getCart(Integer userId);

    void addItem(CartItem cartItem, Integer userId);
}
