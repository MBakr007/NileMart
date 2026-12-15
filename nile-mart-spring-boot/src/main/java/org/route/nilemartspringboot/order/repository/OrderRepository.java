package org.route.nilemartspringboot.order.repository;

import org.route.nilemartspringboot.order.enums.OrderStatus;
import org.route.nilemartspringboot.order.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    // the list only shows order fields, so no relation is loaded and a page is one query (plus the count)
    Page<Order> findByCustomerId(Integer customerId, Pageable pageable);

    Page<Order> findByCustomerIdAndStatus(Integer customerId, OrderStatus status, Pageable pageable);

    // filtering by the customer is the ownership check: another customer's order is simply not found (404)
    @EntityGraph(attributePaths = {"items", "payment"})
    Optional<Order> findByIdAndCustomerId(Integer id, Integer customerId);

    // for staff, who can see every order
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"items", "payment"})
    Optional<Order> findWithItemsById(Integer id);
}
