package org.route.nilemartspringboot.service;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.dto.cart.CartItemRequest;
import org.route.nilemartspringboot.dto.cart.CartResponse;
import org.route.nilemartspringboot.exception.CartException;
import org.route.nilemartspringboot.exception.CustomerException;
import org.route.nilemartspringboot.mapper.CartMapper;
import org.route.nilemartspringboot.model.Cart;
import org.route.nilemartspringboot.model.CartItem;
import org.route.nilemartspringboot.model.Customer;
import org.route.nilemartspringboot.model.Product;
import org.route.nilemartspringboot.properties.StoreProperties;
import org.route.nilemartspringboot.repository.cart.CartRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Slf4j
public class CartService {

    private final CartRepository cartRepository;
    private final CustomerService customerService;
    private final ProductService productService;
    private final CartMapper mapper;
    private final StoreProperties properties;

    public CartService(CartRepository cartRepository, CustomerService customerService,
                       ProductService productService, CartMapper mapper, StoreProperties properties) {
        this.cartRepository = cartRepository;
        this.customerService = customerService;
        this.productService = productService;
        this.mapper = mapper;
        this.properties = properties;
    }

    /**
     * Finds the cart of a customer.
     *
     * @param customerId the customer id
     * @return the cart with its items
     * @throws CartException with {@link HttpStatus#NOT_FOUND} if the customer has no cart
     */
    @Transactional(readOnly = true)
    public CartResponse getCart(Integer customerId) {
        log.info("start getting cart of customer with id: {}", customerId);
        return toCartResponse(findCart(customerId));
    }

    /**
     * Creates an empty cart for a customer.
     *
     * @param customerId the customer id
     * @return the new cart
     * @throws CustomerException with {@link HttpStatus#NOT_FOUND} if the customer does not exist
     * @throws CartException     with {@link HttpStatus#CONFLICT} if the customer already has a cart
     */
    @Transactional
    public CartResponse createCart(Integer customerId) {
        log.info("start creating cart for customer with id: {}", customerId);
        if (cartRepository.existsByCustomerId(customerId)) {
            log.warn("customer with id: {} already has a cart", customerId);
            throw new CartException("Customer with id: " + customerId + " already has a cart", HttpStatus.CONFLICT);
        }
        Cart cart = newCart(customerService.findCustomer(customerId));
        log.info("created cart with id: {} for customer with id: {}", cart.getId(), customerId);
        return toCartResponse(cart);
    }

    /**
     * Adds a product to the customer's cart, creating the cart if the customer has none. If the
     * product is already in the cart, its quantity is increased.
     *
     * @param request the customer, product and quantity
     * @return the updated cart
     * @throws CustomerException with {@link HttpStatus#NOT_FOUND} if the customer does not exist
     * @throws CartException     with {@link HttpStatus#BAD_REQUEST} if the product is inactive, out of stock, or
     *                       the quantity is above the store maximum
     */
    @Transactional
    public CartResponse addItem(CartItemRequest request) {
        log.info("start adding product with id: {} to cart of customer with id: {}",
                request.getProductId(), request.getCustomerId());

        Cart cart = cartRepository.findByCustomerId(request.getCustomerId())
                .orElseGet(() -> newCart(customerService.findCustomer(request.getCustomerId())));
        Product product = productService.findProduct(request.getProductId());

        Optional<CartItem> existingItem = findItem(cart, product.getId());
        int quantity = request.getQuantity() + existingItem.map(CartItem::getQuantity).orElse(0);
        validate(product, quantity);

        CartItem cartItem = existingItem.orElseGet(() -> {
            CartItem item = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .addedAt(LocalDateTime.now())
                    .build();
            cart.getCartItems().add(item);
            return item;
        });
        cartItem.setQuantity(quantity);
        cartItem.setLineTotal(calculateLineTotal(product, quantity));

        Cart savedCart = cartRepository.save(cart);
        log.info("cart of customer with id: {} now has {} of product with id: {}",
                request.getCustomerId(), quantity, product.getId());
        return toCartResponse(savedCart);
    }

    /**
     * Removes a product from the customer's cart.
     *
     * @param customerId the customer id
     * @param productId  the product id
     * @return the updated cart
     * @throws CartException with {@link HttpStatus#NOT_FOUND} if the customer has no cart or the
     *                       product is not in it
     */
    @Transactional
    public CartResponse removeItem(Integer customerId, Integer productId) {
        log.info("start removing product with id: {} from cart of customer with id: {}", productId, customerId);
        Cart cart = findCart(customerId);
        CartItem cartItem = findItem(cart, productId)
                .orElseThrow(() -> {
                    log.warn("product with id: {} is not in cart of customer with id: {}", productId, customerId);
                    return new CartException("Product with id: " + productId + " is not in the cart",
                            HttpStatus.NOT_FOUND);
                });
        // orphanRemoval on Cart.cartItems deletes the row
        cart.getCartItems().remove(cartItem);
        return toCartResponse(cartRepository.save(cart));
    }

    /**
     * Converts a cart to its response and sets the total price, which the mapper leaves empty.
     *
     * @param cart the cart
     * @return the response
     */
    private CartResponse toCartResponse(Cart cart) {
        CartResponse response = mapper.toCartResponse(cart);
        response.setTotalPrice(calculateTotalPrice(cart));
        return response;
    }

    /**
     * Calculates the price of one cart line.
     *
     * @param product  the product in the line
     * @param quantity the quantity of the product
     * @return the product price multiplied by the quantity
     */
    private BigDecimal calculateLineTotal(Product product, int quantity) {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * Calculates the price of the whole cart.
     *
     * @param cart the cart
     * @return the sum of the line totals, zero for an empty cart
     */
    private BigDecimal calculateTotalPrice(Cart cart) {
        return cart.getCartItems().stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Cart findCart(Integer customerId) {
        return cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> {
                    log.warn("no cart is assigned to customer with id: {}", customerId);
                    return new CartException("No cart is assigned to customer with id: " + customerId,
                            HttpStatus.NOT_FOUND);
                });
    }

    private Cart newCart(Customer customer) {
        Cart cart = cartRepository.save(Cart.builder().customer(customer).build());
        customer.setCart(cart);
        return cart;
    }

    private Optional<CartItem> findItem(Cart cart, Integer productId) {
        return cart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();
    }

    /**
     * Checks that a product can be put in a cart with the given total quantity.
     *
     * @throws CartException with {@link HttpStatus#BAD_REQUEST} if it cannot
     */
    private void validate(Product product, int quantity) {
        if (!product.getActive()) {
            throw new CartException("Product with id: " + product.getId() + " is not active", HttpStatus.BAD_REQUEST);
        }
        if (quantity > product.getInStock()) {
            throw new CartException("Only " + product.getInStock() + " of product with id: " + product.getId()
                    + " are in stock", HttpStatus.BAD_REQUEST);
        }
        if (quantity > properties.getMaxProductQuantity()) {
            throw new CartException("A cart cannot have more than " + properties.getMaxProductQuantity()
                    + " of the same product", HttpStatus.BAD_REQUEST);
        }
    }
}
