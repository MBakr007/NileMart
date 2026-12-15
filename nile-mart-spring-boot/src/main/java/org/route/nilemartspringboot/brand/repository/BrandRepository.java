package org.route.nilemartspringboot.brand.repository;

import org.route.nilemartspringboot.brand.model.Brand;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Integer> {

    List<Brand> findByActiveTrue(Sort sort);

    boolean existsByNameIgnoreCase(String name);

    boolean existsBySlug(String slug);
}
