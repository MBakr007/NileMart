package org.route.nilemartspringboot.product.service;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.brand.exception.BrandException;
import org.route.nilemartspringboot.brand.service.BrandService;
import org.route.nilemartspringboot.category.exception.CategoryException;
import org.route.nilemartspringboot.category.model.Category;
import org.route.nilemartspringboot.category.service.CategoryService;
import org.route.nilemartspringboot.product.dto.AddProductRequest;
import org.route.nilemartspringboot.product.dto.ProductResponse;
import org.route.nilemartspringboot.product.exception.ProductException;
import org.route.nilemartspringboot.product.mapper.ProductMapper;
import org.route.nilemartspringboot.product.model.Product;
import org.route.nilemartspringboot.product.repository.ProductRepository;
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
public class ProductService {

    /** Fields a client may sort by. Anything else would make Spring Data throw a 500 error. */
    private static final Set<String> SORT_FIELDS = Set.of("price", "name");

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, CategoryService categoryService, BrandService brandService,
                          ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.brandService = brandService;
        this.productMapper = productMapper;
    }

    /**
     * Finds one page of products. Filtering, sorting and paging are all done by the database.
     *
     * @param size      the number of products per page, at least 1
     * @param page      the page number, starting from zero
     * @param sort      the field to sort by: {@code price} or {@code name}
     * @param direction the sort direction: {@code asc} or {@code desc}
     * @param category  the category name to filter by (case-insensitive), or {@code null} or blank for all categories
     * @return the requested page, with empty content if it is past the last page
     * @throws ProductException with {@link HttpStatus#BAD_REQUEST} if the sort field or direction is not supported
     */
    public Page<ProductResponse> getAllProducts(int size, int page, String sort, String direction, String category) {
        log.info("start getting products with size: {}, page: {}, sort: {}, direction: {}, category: {}",
                size, page, sort, direction, category);

        Pageable pageable = PageRequest.of(page, size, getSort(sort, direction));

        Page<Product> products = (category == null || category.isBlank())
                ? productRepository.findAll(pageable)
                : productRepository.findByCategoryNameIgnoreCase(category.trim(), pageable);

        log.info("returning {} of {} products", products.getNumberOfElements(), products.getTotalElements());
        return products.map(productMapper::toProductResponse);
    }

    /**
     * Saves a new product in an existing category, with an optional existing brand.
     *
     * @param request the product to save
     * @return the saved product, including its generated id
     * @throws CategoryException with {@link HttpStatus#NOT_FOUND} if the category does not exist
     * @throws BrandException    with {@link HttpStatus#NOT_FOUND} if the brand does not exist
     */
    @Transactional
    public ProductResponse saveProduct(AddProductRequest request) {
        log.info("start saving product with name: {}", request.getName());
        Category category = categoryService.findCategory(request.getCategoryId());

        Product product = productMapper.toProduct(request);
        product.setCategory(category);
        if (request.getBrandId() != null) {
            product.setBrand(brandService.findBrand(request.getBrandId()));
        }
        Product savedProduct = productRepository.save(product);
        log.info("saved product with id: {}", savedProduct.getId());
        return productMapper.toProductResponse(savedProduct);
    }

    /**
     * Checks whether customers can buy a product: the product, its category and its brand (if it has one) must
     * all be active. Stock is checked separately.
     */
    public boolean isAvailable(Product product) {
        return product.getActive()
                && product.getCategory().getActive()
                && (product.getBrand() == null || product.getBrand().getActive());
    }

    /**
     * Checks whether a product exists.
     *
     * @param id the product id
     * @return {@code true} if the product exists
     */
    public boolean isProductExist(Integer id) {
        boolean exists = productRepository.existsById(id);
        log.debug("product with id: {} exists: {}", id, exists);
        return exists;
    }

    /**
     * Finds a product by its id.
     *
     * @param id the product id
     * @return the matching product
     * @throws ProductException with {@link HttpStatus#NOT_FOUND} if the product does not exist
     */
    public ProductResponse getProductById(Integer id) {
        log.info("start getting product with id: {}", id);
        return productMapper.toProductResponse(findProduct(id));
    }

    /**
     * Finds a product entity by its id, for services that need the entity rather than the response.
     *
     * @param id the product id
     * @return the matching product
     * @throws ProductException with {@link HttpStatus#NOT_FOUND} if the product does not exist
     */
    public Product findProduct(Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("product with id: {} not found", id);
                    return new ProductException("Product with id: " + id + " not found",
                            HttpStatus.NOT_FOUND);
                });
    }

    /**
     * Builds the sort used for paging. Products with equal values are ordered by id, so a product
     * never moves between pages.
     *
     * @param sort      the field to sort by: {@code price} or {@code name}
     * @param direction the sort direction: {@code asc} or {@code desc}
     * @return the sort
     * @throws ProductException with {@link HttpStatus#BAD_REQUEST} if the sort field or direction is not supported
     */
    private Sort getSort(String sort, String direction) {
        String field = sort.toLowerCase();
        if (!SORT_FIELDS.contains(field)) {
            log.warn("unsupported sort: {}", sort);
            throw new ProductException("Sort must be price or name", HttpStatus.BAD_REQUEST);
        }

        Sort.Direction sortDirection = Sort.Direction.fromOptionalString(direction)
                .orElseThrow(() -> {
                    log.warn("unsupported direction: {}", direction);
                    return new ProductException("Direction must be asc or desc", HttpStatus.BAD_REQUEST);
                });

        return Sort.by(sortDirection, field).and(Sort.by("id"));
    }
}
