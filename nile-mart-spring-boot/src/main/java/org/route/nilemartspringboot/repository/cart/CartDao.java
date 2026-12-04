package org.route.nilemartspringboot.repository.cart;

import org.route.nilemartspringboot.model.Cart;
import org.route.nilemartspringboot.model.CartItem;

public interface CartDao {

    Cart getCart(Integer userId);

    void addItem(CartItem cartItem, Integer userId);
}
