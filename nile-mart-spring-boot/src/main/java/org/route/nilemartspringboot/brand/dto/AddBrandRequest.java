package org.route.nilemartspringboot.brand.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddBrandRequest {
    @Schema(example = "Samsung")
    @NotBlank
    @Size(min = 2, max = 50)
    private String name;

    @Schema(example = "samsung")
    @NotBlank
    @Size(max = 50)
    @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*", message = "must be lower-case letters, digits and hyphens")
    private String slug;
}
