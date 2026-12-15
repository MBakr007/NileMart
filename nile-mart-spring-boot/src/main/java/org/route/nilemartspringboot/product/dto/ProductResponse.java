package org.route.nilemartspringboot.product.dto;

import lombok.Data;
import org.route.nilemartspringboot.category.dto.CategoryResponse;

import java.math.BigDecimal;

@Data
public class ProductResponse {
    private Integer id;
    private String name;
    private CategoryResponse category;
    // the brand name, or null if the product has no brand
    private String brand;
    private BigDecimal price;
}
