package org.route.nilemartspringboot.shipping.repository;

import org.route.nilemartspringboot.shipping.model.ShippingZone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ShippingZoneRepository extends JpaRepository<ShippingZone, Integer> {

    Optional<ShippingZone> findByCode(String code);
}
