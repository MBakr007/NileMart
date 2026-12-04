package org.route.nilemartspringboot.repository.product;

import org.route.nilemartspringboot.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // the entity graph loads the category in the same query instead of one extra query per product

    @Override
    @EntityGraph(attributePaths = "category")
    Page<Product> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Page<Product> findByCategoryNameIgnoreCase(String categoryName, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    List<Product> findByInStockGreaterThan(Integer inStock);
}
