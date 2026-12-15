package org.route.nilemartspringboot.address.repository;

import org.route.nilemartspringboot.address.model.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Integer> {

    // another customer's address is not found, so it cannot be used for an order
    Optional<Address> findByIdAndUserId(Integer id, Integer userId);

    long countByUserId(Integer userId);
}
