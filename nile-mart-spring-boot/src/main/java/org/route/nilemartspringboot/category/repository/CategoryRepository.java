package org.route.nilemartspringboot.category.repository;

import org.route.nilemartspringboot.category.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {

    Page<Category> findByActive(Boolean active, Pageable pageable);

    Optional<Category> findBySlug(String slug);
}
