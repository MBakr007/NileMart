package org.route.nilemartspringboot.repository.product;

import org.route.nilemartspringboot.model.Product;

import java.math.BigDecimal;
import java.util.List;

public interface ProductDao {
    List<Product> findAll();

    void save(Product product);

    Product findById(Integer id);

    void deleteById(Integer id);

    void updatePriceById(Integer id, BigDecimal price);
}
