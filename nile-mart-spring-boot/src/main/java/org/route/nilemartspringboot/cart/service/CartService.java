package org.route.nilemartspringboot.cart.service;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.cart.dto.CartItemRequest;
import org.route.nilemartspringboot.cart.dto.CartItemResponse;
import org.route.nilemartspringboot.cart.dto.CartResponse;
import org.route.nilemartspringboot.cart.dto.UpdateCartItemRequest;
import org.route.nilemartspringboot.cart.exception.CartException;
import org.route.nilemartspringboot.cart.mapper.CartMapper;
import org.route.nilemartspringboot.cart.model.Cart;
import org.route.nilemartspringboot.cart.model.CartItem;
import org.route.nilemartspringboot.cart.repository.CartRepository;
import org.route.nilemartspringboot.common.properties.StoreProperties;
import org.route.nilemartspringboot.product.model.Product;
import org.route.nilemartspringboot.product.service.ProductService;
import org.route.nilemartspringboot.user.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * The customer's cart. Each customer has one cart, created when they register. The cart is always priced at the
 * current product prices, and adding to it does not reserve stock: placing an order does.
 */
@Service
@Slf4j
public class CartService {

    private final CartRepository cartRepository;
    private final ProductService productService;
    private final CartMapper mapper;
    private final StoreProperties properties;

    public CartService(CartRepository cartRepository, ProductService productService, CartMapper mapper,
                       StoreProperties properties) {
        this.cartRepository = cartRepository;
        this.productService = productService;
        this.mapper = mapper;
        this.properties = properties;
    }

    /**
     * Finds the customer's cart, priced at the current product prices.
     *
     * @throws CartException with {@link HttpStatus#NOT_FOUND} if the user has no cart
     */
    public CartResponse getCart(Integer userId) {
        log.info("start getting cart of user with id: {}", userId);
        return toCartResponse(findCart(userId));
    }

    /** Creates the empty cart of a new customer. */
    @Transactional
    public Cart createCart(User user) {
        Cart cart = cartRepository.save(Cart.builder().user(user).build());
        user.setCart(cart);
        log.info("created cart with id: {} for user with id: {}", cart.getId(), user.getId());
        return cart;
    }

    /**
     * Adds a product to the customer's cart. If the product is already in the cart, its quantity is increased
     * instead of adding a second line (2 then 3 more is one line of 5).
     *
     * @throws CartException with {@link HttpStatus#CONFLICT} if the product is unavailable or out of stock, the
     *                       quantity is above the limit, or the cart is full
     */
    @Transactional
    public CartResponse addItem(Integer userId, CartItemRequest request) {
        log.info("start adding {} of product with id: {} to cart of user with id: {}",
                request.getQuantity(), request.getProductId(), userId);
        Cart cart = findCart(userId);
        Product product = productService.findProduct(request.getProductId());

        Optional<CartItem> existingItem = findItem(cart, product.getId());
        if (existingItem.isEmpty() && cart.getCartItems().size() >= properties.getMaxCartLines()) {
            log.warn("cart of user with id: {} is full", userId);
            throw new CartException("Your cart can hold at most " + properties.getMaxCartLines() + " products",
                    HttpStatus.CONFLICT);
        }
        int quantity = request.getQuantity() + existingItem.map(CartItem::getQuantity).orElse(0);
        checkCanAdd(product, quantity);

        CartItem cartItem = existingItem.orElseGet(() -> {
            CartItem item = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .addedAt(LocalDateTime.now())
                    .build();
            cart.getCartItems().add(item);
            return item;
        });
        setQuantity(cartItem, quantity);
        log.info("cart of user with id: {} now has {} of product with id: {}", userId, quantity, product.getId());
        return toCartResponse(cartRepository.save(cart));
    }

    /**
     * Changes the quantity of a product in the customer's cart. A quantity of 0 removes the line.
     *
     * @throws CartException with {@link HttpStatus#NOT_FOUND} if the product is not in the cart;
     *                       {@link HttpStatus#CONFLICT} if the product is unavailable or out of stock, or the
     *                       quantity is above the limit
     */
    @Transactional
    public CartResponse updateItem(Integer userId, Integer productId, UpdateCartItemRequest request) {
        log.info("start setting quantity of product with id: {} to {} in cart of user with id: {}",
                productId, request.getQuantity(), userId);
        if (request.getQuantity() == 0) {
            return removeItem(userId, productId);
        }
        Cart cart = findCart(userId);
        CartItem cartItem = findItemOrThrow(cart, productId, userId);
        checkCanAdd(cartItem.getProduct(), request.getQuantity());
        setQuantity(cartItem, request.getQuantity());
        return toCartResponse(cartRepository.save(cart));
    }

    /**
     * Removes a product from the customer's cart.
     *
     * @throws CartException with {@link HttpStatus#NOT_FOUND} if the product is not in the cart
     */
    @Transactional
    public CartResponse removeItem(Integer userId, Integer productId) {
        log.info("start removing product with id: {} from cart of user with id: {}", productId, userId);
        Cart cart = findCart(userId);
        CartItem cartItem = findItemOrThrow(cart, productId, userId);
        // orphanRemoval on Cart.cartItems deletes the row
        cart.getCartItems().remove(cartItem);
        return toCartResponse(cartRepository.save(cart));
    }

    /**
     * Finds the cart entity of a user, with its items and their products.
     *
     * @throws CartException with {@link HttpStatus#NOT_FOUND} if the user has no cart
     */
    public Cart findCart(Integer userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("no cart is assigned to user with id: {}", userId);
                    return new CartException("No cart is assigned to user with id: " + userId,
                            HttpStatus.NOT_FOUND);
                });
    }

    /** Converts a cart to its response, with every line and the subtotal at the current product prices. */
    private CartResponse toCartResponse(Cart cart) {
        CartResponse response = mapper.toCartResponse(cart);
        List<CartItemResponse> items = cart.getCartItems().stream()
                .map(item -> {
                    CartItemResponse itemResponse = mapper.toCartItemResponse(item);
                    itemResponse.setLineTotal(calculateLineTotal(item.getProduct(), item.getQuantity()));
                    return itemResponse;
                })
                .toList();
        response.setCartItems(items);
        response.setTotalPrice(items.stream()
                .map(CartItemResponse::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return response;
    }

    private void setQuantity(CartItem cartItem, int quantity) {
        cartItem.setQuantity(quantity);
        cartItem.setLineTotal(calculateLineTotal(cartItem.getProduct(), quantity));
    }

    /** The current product price multiplied by the quantity. */
    private BigDecimal calculateLineTotal(Product product, int quantity) {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    private Optional<CartItem> findItem(Cart cart, Integer productId) {
        return cart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();
    }

    private CartItem findItemOrThrow(Cart cart, Integer productId, Integer userId) {
        return findItem(cart, productId)
                .orElseThrow(() -> {
                    log.warn("product with id: {} is not in cart of user with id: {}", productId, userId);
                    return new CartException("Product with id: " + productId + " is not in the cart",
                            HttpStatus.NOT_FOUND);
                });
    }

    /**
     * Checks that a product can be in the cart with the given quantity: it must be visible and in stock, and the
     * quantity cannot exceed the per-product limit or the current stock, whichever is lower.
     *
     * @throws CartException with {@link HttpStatus#CONFLICT} if it cannot
     */
    private void checkCanAdd(Product product, int quantity) {
        if (!productService.isAvailable(product)) {
            throw new CartException("Product is not available", HttpStatus.CONFLICT);
        }
        if (product.getInStock() == 0) {
            throw new CartException("Product is out of stock", HttpStatus.CONFLICT);
        }
        int maxQuantity = Math.min(properties.getMaxProductQuantity(), product.getInStock());
        if (quantity > maxQuantity) {
            log.warn("product with id: {} allows {} units, {} were asked for", product.getId(), maxQuantity, quantity);
            throw new CartException("Only " + maxQuantity + " units available", HttpStatus.CONFLICT);
        }
    }
}
