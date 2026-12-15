package org.route.nilemartspringboot.category.service;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.category.dto.AddCategoryRequest;
import org.route.nilemartspringboot.category.dto.CategoryResponse;
import org.route.nilemartspringboot.category.exception.CategoryException;
import org.route.nilemartspringboot.category.mapper.CategoryMapper;
import org.route.nilemartspringboot.category.model.Category;
import org.route.nilemartspringboot.category.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Slf4j
public class CategoryService {

    /** Fields a client may sort by. Anything else would make Spring Data throw a 500 error. */
    private static final Set<String> SORT_FIELDS = Set.of("name", "slug");

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    /**
     * Finds one page of categories. Filtering, sorting and paging are all done by the database.
     *
     * @param size      the number of categories per page, at least 1
     * @param page      the page number, starting from zero
     * @param sort      the field to sort by: {@code name} or {@code slug}
     * @param direction the sort direction: {@code asc} or {@code desc}
     * @param active    the active value to filter by, or {@code null} for all categories
     * @return the requested page, with empty content if it is past the last page
     * @throws CategoryException with {@link HttpStatus#BAD_REQUEST} if the sort field or direction is not supported
     */
    public Page<CategoryResponse> getAllCategories(int size, int page, String sort, String direction, Boolean active) {
        log.info("start getting categories with size: {}, page: {}, sort: {}, direction: {}, active: {}",
                size, page, sort, direction, active);

        Pageable pageable = PageRequest.of(page, size, getSort(sort, direction));

        Page<Category> categories = active == null
                ? categoryRepository.findAll(pageable)
                : categoryRepository.findByActive(active, pageable);

        log.info("returning {} of {} categories", categories.getNumberOfElements(), categories.getTotalElements());
        return categories.map(categoryMapper::toCategoryResponse);
    }

    /**
     * Finds a category by its slug.
     *
     * @param slug the category slug, for example {@code mobile-phones}
     * @return the matching category
     * @throws CategoryException with {@link HttpStatus#NOT_FOUND} if the category does not exist
     */
    public CategoryResponse getCategoryBySlug(String slug) {
        log.info("start getting category with slug: {}", slug);
        return categoryRepository.findBySlug(slug.trim().toLowerCase())
                .map(categoryMapper::toCategoryResponse)
                .orElseThrow(() -> {
                    log.warn("category with slug: {} not found", slug);
                    return new CategoryException("Category with slug: " + slug + " not found", HttpStatus.NOT_FOUND);
                });
    }

    /**
     * Saves a new category.
     *
     * @param request the category to save
     * @return the saved category, including its generated id
     */
    @Transactional
    public CategoryResponse saveCategory(AddCategoryRequest request) {
        log.info("start saving category with name: {}", request.getName());
        Category savedCategory = categoryRepository.save(categoryMapper.toCategory(request));
        log.info("saved category with id: {}", savedCategory.getId());
        return categoryMapper.toCategoryResponse(savedCategory);
    }

    /**
     * Deletes a category by its id. Because of {@code orphanRemoval} on {@link Category#getProducts()},
     * the products of the category are deleted with it.
     *
     * @param id the category id
     * @throws CategoryException with {@link HttpStatus#NOT_FOUND} if the category does not exist
     */
    @Transactional
    public void deleteCategory(Integer id) {
        log.info("start deleting category with id: {}", id);
        categoryRepository.delete(findCategory(id));
        log.info("deleted category with id: {}", id);
    }

    /**
     * Finds a category entity by its id, for services that need the entity rather than the response.
     *
     * @param id the category id
     * @return the matching category
     * @throws CategoryException with {@link HttpStatus#NOT_FOUND} if the category does not exist
     */
    public Category findCategory(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("category with id: {} not found", id);
                    return new CategoryException("Category with id: " + id + " not found", HttpStatus.NOT_FOUND);
                });
    }

    /**
     * Builds the sort used for paging. Categories with equal values are ordered by id, so a category
     * never moves between pages.
     *
     * @param sort      the field to sort by: {@code name} or {@code slug}
     * @param direction the sort direction: {@code asc} or {@code desc}
     * @return the sort
     * @throws CategoryException with {@link HttpStatus#BAD_REQUEST} if the sort field or direction is not supported
     */
    private Sort getSort(String sort, String direction) {
        String field = sort.toLowerCase();
        if (!SORT_FIELDS.contains(field)) {
            log.warn("unsupported sort: {}", sort);
            throw new CategoryException("Sort must be name or slug", HttpStatus.BAD_REQUEST);
        }

        Sort.Direction sortDirection = Sort.Direction.fromOptionalString(direction)
                .orElseThrow(() -> {
                    log.warn("unsupported direction: {}", direction);
                    return new CategoryException("Direction must be asc or desc", HttpStatus.BAD_REQUEST);
                });

        return Sort.by(sortDirection, field).and(Sort.by("id"));
    }
}
