package org.route.nilemartspringboot.product.repository;

import org.route.nilemartspringboot.product.model.Product;

import java.math.BigDecimal;
import java.util.List;

public interface ProductDao {
    List<Product> findAll();

    void save(Product product);

    Product findById(Integer id);

    void deleteById(Integer id);

    void updatePriceById(Integer id, BigDecimal price);
}
