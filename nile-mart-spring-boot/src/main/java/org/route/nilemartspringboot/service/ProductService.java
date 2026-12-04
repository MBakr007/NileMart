package org.route.nilemartspringboot.service;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.dto.product.AddProductRequest;
import org.route.nilemartspringboot.dto.product.ProductResponse;
import org.route.nilemartspringboot.exception.CategoryException;
import org.route.nilemartspringboot.exception.ProductException;
import org.route.nilemartspringboot.mapper.product.ProductMapper;
import org.route.nilemartspringboot.model.Category;
import org.route.nilemartspringboot.model.Product;
import org.route.nilemartspringboot.properties.StoreProperties;
import org.route.nilemartspringboot.repository.product.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
public class ProductService {

    /** Fields a client may sort by. Anything else would make Spring Data throw a 500 error. */
    private static final Set<String> SORT_FIELDS = Set.of("price", "name");

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final StoreProperties storeProperties;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, CategoryService categoryService,
                          StoreProperties storeProperties, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.storeProperties = storeProperties;
        this.productMapper = productMapper;
    }

    /**
     * Finds all products that are in stock.
     *
     * @return the products with a stock quantity above zero
     */
    public List<ProductResponse> getAvailableProducts() {
        log.info("start getting available products");
        List<ProductResponse> availableProducts = productRepository.findByInStockGreaterThan(0).stream()
                .map(productMapper::toProductResponse)
                .toList();
        log.info("found {} available products", availableProducts.size());
        return availableProducts;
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
     * Saves a new product in an existing category.
     *
     * @param request the product to save
     * @return the saved product, including its generated id
     * @throws CategoryException with {@link HttpStatus#NOT_FOUND} if the category does not exist
     */
    @Transactional
    public ProductResponse saveProduct(AddProductRequest request) {
        log.info("start saving product with name: {}", request.getName());
        Category category = categoryService.findCategory(request.getCategoryId());

        Product product = productMapper.toProduct(request);
        product.setCategory(category);
        Product savedProduct = productRepository.save(product);
        log.info("saved product with id: {}", savedProduct.getId());
        return productMapper.toProductResponse(savedProduct);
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
     * Finds all products with VAT added to their prices. The stored prices are not changed.
     *
     * @return all products with VAT-inclusive prices
     */
    public List<ProductResponse> getAllProductWithVat() {
        log.info("start getting products with vat rate: {}", storeProperties.getVatRate());
        BigDecimal totalVat = BigDecimal.ONE.add(storeProperties.getVatRate());
        List<ProductResponse> products = productRepository.findAll().stream()
                .map(p -> {
                    ProductResponse response = productMapper.toProductResponse(p);
                    response.setPrice(p.getPrice().multiply(totalVat));
                    return response;
                })
                .toList();
        log.info("found {} products with vat", products.size());
        return products;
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
    Product findProduct(Integer id) {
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
