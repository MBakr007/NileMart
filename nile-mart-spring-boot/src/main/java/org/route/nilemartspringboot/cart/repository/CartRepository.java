package org.route.nilemartspringboot.cart.repository;

import org.route.nilemartspringboot.cart.model.Cart;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Integer> {

    @Override
    @EntityGraph(attributePaths = {"cartItems", "cartItems.product"})
    List<Cart> findAll();

    @EntityGraph(attributePaths = {"user", "cartItems", "cartItems.product"})
    Optional<Cart> findByUserId(Integer userId);

    boolean existsByUserId(Integer userId);
}
