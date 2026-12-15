package org.route.nilemartspringboot.category.repository;

import org.route.nilemartspringboot.category.model.Category;

import java.util.List;

public interface CategoryDao {
    List<Category> findAll();

    void save(Category category);

    Category findById(Integer id);

    void deleteById(Integer id);

    void updateActiveById(Integer id, boolean active);
}
