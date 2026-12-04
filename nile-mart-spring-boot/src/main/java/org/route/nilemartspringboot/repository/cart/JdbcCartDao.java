package org.route.nilemartspringboot.repository.cart;

import org.route.nilemartspringboot.enums.AccountStatus;
import org.route.nilemartspringboot.enums.Role;
import org.route.nilemartspringboot.exception.CartException;
import org.route.nilemartspringboot.mapper.product.ProductRowMapper;
import org.route.nilemartspringboot.model.Cart;
import org.route.nilemartspringboot.model.CartItem;
import org.route.nilemartspringboot.model.CartItemId;
import org.route.nilemartspringboot.model.Customer;
import org.route.nilemartspringboot.model.Product;
import org.route.nilemartspringboot.repository.Database;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDateTime;

/**
 * {@link CartDao} implementation that reads and writes carts using plain JDBC.
 */
@Repository
public class JdbcCartDao implements CartDao {

    private static final String SELECT_CART = """
            select ca.id as cart_id,
                   cu.id, cu.name, cu.hash_password, cu.role, cu.account_status, cu.email, cu.phone
            from carts ca
            join customers cu on cu.id = ca.customer_id
            where ca.customer_id = ?
            """;

    // the product and category columns use the aliases ProductRowMapper expects
    private static final String SELECT_CART_ITEMS = """
            select ci.quantity, ci.added_at, ci.line_total,
                   p.id, p.name, p.price, p.in_stock, p.active,
                   c.id as category_id, c.name as category_name, c.slug as category_slug, c.active as category_active
            from cart_items ci
            join products p on p.id = ci.product_id
            join categories c on c.id = p.category_id
            where ci.cart_id = ?
            """;

    private final ProductRowMapper productRowMapper;

    public JdbcCartDao(ProductRowMapper productRowMapper) {
        this.productRowMapper = productRowMapper;
    }

    /**
     * Finds the cart of a customer with the customer and all cart items. Uses one query for the cart
     * and customer, and a second one for the items with their products and categories.
     *
     * @param customerId the customer id
     * @return the cart
     * @throws CartException with {@link HttpStatus#NOT_FOUND} if the customer has no cart, or
     *                       {@link HttpStatus#INTERNAL_SERVER_ERROR} for any database problem
     */
    @Override
    public Cart getCart(Integer customerId) {
        try (Connection conn = Database.getConnection()) {

            Cart cart;
            try (PreparedStatement ps = conn.prepareStatement(SELECT_CART)) {
                ps.setInt(1, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new CartException("No cart is assigned to customer with id: " + customerId,
                                HttpStatus.NOT_FOUND);
                    }
                    cart = new Cart();
                    cart.setId(rs.getInt("cart_id"));
                    cart.setCustomer(mapCustomer(rs));
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(SELECT_CART_ITEMS)) {
                ps.setInt(1, cart.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    int rowNum = 0;
                    while (rs.next()) {
                        cart.getCartItems().add(mapCartItem(rs, cart, rowNum++));
                    }
                }
            }
            return cart;

        } catch (SQLException e) {
            throw new CartException("Database error while fetching cart of customer with id: " + customerId
                    + " -> " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Adds an item to the cart of a customer. The cart id is looked up from the customer id in the
     * same statement, so no row is inserted if the customer has no cart.
     *
     * <p>Spring JdbcTemplate version (kept for reference):
     * <pre>{@code
     * try {
     *     int rows = jdbcTemplate.update(sql, cartItem.getProduct().getId(), cartItem.getQuantity(),
     *             cartItem.getAddedAt(), cartItem.getLineTotal(), customerId);
     *     if (rows == 0) {
     *         throw new CartException("No cart is assigned to customer with id: " + customerId,
     *                 HttpStatus.NOT_FOUND);
     *     }
     * } catch (DuplicateKeyException e) {
     *     throw new CartException("Product is already in the cart", HttpStatus.CONFLICT);
     * } catch (DataAccessException e) {
     *     throw new CartException("Database error while adding item -> " + e.getMessage(),
     *             HttpStatus.INTERNAL_SERVER_ERROR);
     * }
     * }</pre>
     *
     * @param cartItem   the item to add, with its product, quantity, added date and line total
     * @param customerId the customer id
     * @throws CartException with {@link HttpStatus#NOT_FOUND} if the customer has no cart,
     *                       {@link HttpStatus#CONFLICT} if the product is already in the cart, or
     *                       {@link HttpStatus#INTERNAL_SERVER_ERROR} for any other database problem
     */
    @Override
    public void addItem(CartItem cartItem, Integer customerId) {
        String sql = """
                insert into cart_items (cart_id, product_id, quantity, added_at, line_total)
                select id, ?, ?, ?, ? from carts where customer_id = ?
                """;

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cartItem.getProduct().getId());
            ps.setInt(2, cartItem.getQuantity());
            ps.setObject(3, cartItem.getAddedAt());
            ps.setBigDecimal(4, cartItem.getLineTotal());
            ps.setInt(5, customerId);

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new CartException("No cart is assigned to customer with id: " + customerId,
                        HttpStatus.NOT_FOUND);
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            // (cart_id, product_id) is the primary key, so the product is already in the cart
            throw new CartException("Product with id: " + cartItem.getProduct().getId() + " is already in the cart",
                    HttpStatus.CONFLICT);
        } catch (SQLException e) {
            throw new CartException("Database error while adding item to cart of customer with id: " + customerId
                    + " -> " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Converts the customer columns of the current row into a {@link Customer}.
     */
    private Customer mapCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setId(rs.getInt("id"));
        customer.setName(rs.getString("name"));
        customer.setHashPassword(rs.getString("hash_password"));
        // the enums are stored by name (EnumType.STRING)
        customer.setRole(Role.valueOf(rs.getString("role")));
        customer.setAccountStatus(AccountStatus.valueOf(rs.getString("account_status")));
        customer.setEmail(rs.getString("email"));
        customer.setPhone(rs.getString("phone"));
        return customer;
    }

    /**
     * Converts the current row into a {@link CartItem} that belongs to the given cart.
     */
    private CartItem mapCartItem(ResultSet rs, Cart cart, int rowNum) throws SQLException {
        Product product = productRowMapper.mapRow(rs, rowNum);

        CartItem cartItem = new CartItem();
        cartItem.setCartItemId(new CartItemId(cart.getId(), product.getId()));
        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(rs.getInt("quantity"));
        cartItem.setAddedAt(rs.getObject("added_at", LocalDateTime.class));
        cartItem.setLineTotal(rs.getBigDecimal("line_total"));
        return cartItem;
    }
}
