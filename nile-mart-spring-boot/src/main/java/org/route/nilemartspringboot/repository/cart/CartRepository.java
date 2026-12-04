package org.route.nilemartspringboot.repository.cart;

import org.route.nilemartspringboot.model.Cart;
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

    @EntityGraph(attributePaths = {"customer", "cartItems", "cartItems.product"})
    Optional<Cart> findByCustomerId(Integer customerId);

    boolean existsByCustomerId(Integer customerId);
}
