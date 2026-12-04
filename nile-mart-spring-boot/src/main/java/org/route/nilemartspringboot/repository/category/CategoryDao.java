package org.route.nilemartspringboot.repository.category;

import org.route.nilemartspringboot.model.Category;

import java.util.List;

public interface CategoryDao {
    List<Category> findAll();

    void save(Category category);

    Category findById(Integer id);

    void deleteById(Integer id);

    void updateActiveById(Integer id, boolean active);
}
