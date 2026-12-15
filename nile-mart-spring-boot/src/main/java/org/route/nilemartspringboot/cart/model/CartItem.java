package org.route.nilemartspringboot.cart.model;

import org.route.nilemartspringboot.product.model.Product;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "cart_items")
public class CartItem {
    @EmbeddedId
    @Builder.Default
    private CartItemId cartItemId = new CartItemId();
    @ManyToOne(optional = false)
    @JoinColumn(name = "cart_id", nullable = false)
    @MapsId("cartId")
    private Cart cart;
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    @MapsId("productId")
    private Product product;
    @Column(nullable = false)
    private Integer quantity;
    @Column(name = "added_at", nullable = false)
    private LocalDateTime addedAt;
    @Column(name = "line_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal;
}
