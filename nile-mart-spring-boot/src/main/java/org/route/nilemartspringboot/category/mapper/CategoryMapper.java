package org.route.nilemartspringboot.category.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.route.nilemartspringboot.category.dto.AddCategoryRequest;
import org.route.nilemartspringboot.category.dto.CategoryResponse;
import org.route.nilemartspringboot.category.model.Category;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryResponse toCategoryResponse(Category category);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "products", ignore = true)
    Category toCategory(AddCategoryRequest request);
}
