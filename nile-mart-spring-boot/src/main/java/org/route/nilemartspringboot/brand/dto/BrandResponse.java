package org.route.nilemartspringboot.brand.dto;

import lombok.Data;

@Data
public class BrandResponse {
    private Integer id;
    private String name;
    private String slug;
    private Boolean active;
}
