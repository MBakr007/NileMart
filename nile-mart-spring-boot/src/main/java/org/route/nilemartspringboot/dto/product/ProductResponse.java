package org.route.nilemartspringboot.dto.product;

import lombok.Data;
import org.route.nilemartspringboot.dto.category.CategoryResponse;

import java.math.BigDecimal;

@Data
public class ProductResponse {
    private Integer id;
    private String name;
    private CategoryResponse category;
    private BigDecimal price;
}
