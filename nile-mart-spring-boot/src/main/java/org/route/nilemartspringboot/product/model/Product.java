package org.route.nilemartspringboot.product.model;

import org.route.nilemartspringboot.brand.model.Brand;
import org.route.nilemartspringboot.category.model.Category;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false, length = 200)
    private String name;
    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    // optional: a product may have no brand
    @ManyToOne
    @JoinColumn(name = "brand_id")
    private Brand brand;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
    @Column(name = "in_stock", nullable = false)
    private Integer inStock;
    @Column(nullable = false)
    private Boolean active;
    // detects two orders changing the stock of the same product at the same time
    // (left null on new products so Spring Data still sees them as new; the column defaults to 0)
    @Version
    @ColumnDefault("0")
    @Column(nullable = false)
    private Integer version;
}
