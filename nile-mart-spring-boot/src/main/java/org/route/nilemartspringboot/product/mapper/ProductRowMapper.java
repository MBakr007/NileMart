package org.route.nilemartspringboot.product.mapper;

import org.route.nilemartspringboot.category.model.Category;
import org.route.nilemartspringboot.product.model.Product;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Converts a row of products joined with categories into a {@link Product} with its {@link Category}.
 *
 * <p>The query must select these columns (the category columns are aliased because the
 * categories table also has {@code id}, {@code name} and {@code active}):
 * <pre>{@code
 * p.id, p.name, p.price, p.in_stock, p.active,
 * c.id as category_id, c.name as category_name, c.slug as category_slug, c.active as category_active
 * }</pre>
 */
@Component
public class ProductRowMapper implements RowMapper<Product> {
    @Override
    public Product mapRow(ResultSet rs, int rowNum) throws SQLException {
        Category category = new Category();
        category.setId(rs.getInt("category_id"));
        category.setName(rs.getString("category_name"));
        category.setSlug(rs.getString("category_slug"));
        category.setActive(rs.getBoolean("category_active"));

        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setCategory(category);
        product.setPrice(rs.getBigDecimal("price"));
        product.setInStock(rs.getInt("in_stock"));
        product.setActive(rs.getBoolean("active"));
        return product;
    }
}
