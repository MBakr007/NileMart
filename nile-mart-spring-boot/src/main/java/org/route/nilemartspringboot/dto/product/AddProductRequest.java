package org.route.nilemartspringboot.dto.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddProductRequest {
    @NotBlank
    private String sku;
    @NotBlank
    @Size(max = 200)
    private String name;
    // the client sends the id of an existing category, not the whole category
    @NotNull
    @Positive
    private Integer categoryId;
    @NotNull
    @Positive
    private BigDecimal price;
    @NotNull
    @PositiveOrZero
    private Integer inStock;
    @NotNull
    private Boolean active;
}
