package org.route.nilemartspringboot.brand.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BrandStatusRequest {
    /** false hides every product of the brand from customers; true shows them again. */
    @NotNull
    private Boolean active;
}
