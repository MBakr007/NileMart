package org.route.nilemartspringboot.service;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.dto.cart.CartItemRequest;
import org.route.nilemartspringboot.dto.cart.CartResponse;
import org.route.nilemartspringboot.exception.CartException;
import org.route.nilemartspringboot.exception.UserException;
import org.route.nilemartspringboot.mapper.CartMapper;
import org.route.nilemartspringboot.model.Cart;
import org.route.nilemartspringboot.model.CartItem;
import org.route.nilemartspringboot.model.User;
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
    private final UserService userService;
    private final ProductService productService;
    private final CartMapper mapper;
    private final StoreProperties properties;

    public CartService(CartRepository cartRepository, UserService userService,
                       ProductService productService, CartMapper mapper, StoreProperties properties) {
        this.cartRepository = cartRepository;
        this.userService = userService;
        this.productService = productService;
        this.mapper = mapper;
        this.properties = properties;
    }

    /**
     * Finds the cart of a user.
     *
     * @param userId the user id
     * @return the cart with its items
     * @throws CartException with {@link HttpStatus#NOT_FOUND} if the user has no cart
     */
    @Transactional(readOnly = true)
    public CartResponse getCart(Integer userId) {
        log.info("start getting cart of user with id: {}", userId);
        return toCartResponse(findCart(userId));
    }

    /**
     * Creates an empty cart for a user.
     *
     * @param userId the user id
     * @return the new cart
     * @throws UserException with {@link HttpStatus#NOT_FOUND} if the user does not exist
     * @throws CartException     with {@link HttpStatus#CONFLICT} if the user already has a cart
     */
    @Transactional
    public CartResponse createCart(Integer userId) {
        log.info("start creating cart for user with id: {}", userId);
        if (cartRepository.existsByUserId(userId)) {
            log.warn("user with id: {} already has a cart", userId);
            throw new CartException("User with id: " + userId + " already has a cart", HttpStatus.CONFLICT);
        }
        Cart cart = newCart(userService.findUser(userId));
        log.info("created cart with id: {} for user with id: {}", cart.getId(), userId);
        return toCartResponse(cart);
    }

    /**
     * Adds a product to the user's cart, creating the cart if the user has none. If the
     * product is already in the cart, its quantity is increased.
     *
     * @param request the user, product and quantity
     * @return the updated cart
     * @throws UserException with {@link HttpStatus#NOT_FOUND} if the user does not exist
     * @throws CartException     with {@link HttpStatus#BAD_REQUEST} if the product is inactive, out of stock, or
     *                       the quantity is above the store maximum
     */
    @Transactional
    public CartResponse addItem(CartItemRequest request) {
        log.info("start adding product with id: {} to cart of user with id: {}",
                request.getProductId(), request.getUserId());

        Cart cart = cartRepository.findByUserId(request.getUserId())
                .orElseGet(() -> newCart(userService.findUser(request.getUserId())));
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
        log.info("cart of user with id: {} now has {} of product with id: {}",
                request.getUserId(), quantity, product.getId());
        return toCartResponse(savedCart);
    }

    /**
     * Removes a product from the user's cart.
     *
     * @param userId the user id
     * @param productId  the product id
     * @return the updated cart
     * @throws CartException with {@link HttpStatus#NOT_FOUND} if the user has no cart or the
     *                       product is not in it
     */
    @Transactional
    public CartResponse removeItem(Integer userId, Integer productId) {
        log.info("start removing product with id: {} from cart of user with id: {}", productId, userId);
        Cart cart = findCart(userId);
        CartItem cartItem = findItem(cart, productId)
                .orElseThrow(() -> {
                    log.warn("product with id: {} is not in cart of user with id: {}", productId, userId);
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

    private Cart findCart(Integer userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("no cart is assigned to user with id: {}", userId);
                    return new CartException("No cart is assigned to user with id: " + userId,
                            HttpStatus.NOT_FOUND);
                });
    }

    private Cart newCart(User user) {
        Cart cart = cartRepository.save(Cart.builder().user(user).build());
        user.setCart(cart);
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
