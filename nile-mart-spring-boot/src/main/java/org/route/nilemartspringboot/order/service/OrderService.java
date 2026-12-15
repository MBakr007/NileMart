package org.route.nilemartspringboot.order.service;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.address.model.Address;
import org.route.nilemartspringboot.address.service.AddressService;
import org.route.nilemartspringboot.cart.model.Cart;
import org.route.nilemartspringboot.cart.model.CartItem;
import org.route.nilemartspringboot.cart.service.CartService;
import org.route.nilemartspringboot.common.properties.StoreProperties;
import org.route.nilemartspringboot.order.dto.CancelOrderRequest;
import org.route.nilemartspringboot.order.dto.CheckoutPreviewResponse;
import org.route.nilemartspringboot.order.dto.CheckoutRequest;
import org.route.nilemartspringboot.order.dto.OrderDetailsResponse;
import org.route.nilemartspringboot.order.dto.OrderLineResponse;
import org.route.nilemartspringboot.order.dto.OrderSummaryResponse;
import org.route.nilemartspringboot.order.dto.PriceBreakdown;
import org.route.nilemartspringboot.order.enums.CancelReason;
import org.route.nilemartspringboot.order.enums.OrderStatus;
import org.route.nilemartspringboot.order.exception.OrderException;
import org.route.nilemartspringboot.order.mapper.OrderMapper;
import org.route.nilemartspringboot.order.model.Order;
import org.route.nilemartspringboot.order.model.OrderItem;
import org.route.nilemartspringboot.order.repository.OrderRepository;
import org.route.nilemartspringboot.payment.enums.PaymentMethod;
import org.route.nilemartspringboot.payment.enums.PaymentStatus;
import org.route.nilemartspringboot.payment.model.Payment;
import org.route.nilemartspringboot.product.model.Product;
import org.route.nilemartspringboot.product.service.ProductService;
import org.route.nilemartspringboot.user.enums.Role;
import org.route.nilemartspringboot.user.model.User;
import org.route.nilemartspringboot.user.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

/**
 * Checkout, orders and the order status lifecycle. The customer API and the back office both call this
 * service, so each rule is written once. An order is identified by its id.
 */
@Service
@Slf4j
public class OrderService {

    // every date and time in NileMart is in Cairo time, whatever the server's own time zone
    private static final ZoneId CAIRO = ZoneId.of("Africa/Cairo");

    static final int MAX_PAGE_SIZE = 100;
    private static final Set<OrderStatus> CUSTOMER_CANCELLABLE = Set.of(OrderStatus.PENDING_PAYMENT, OrderStatus.CONFIRMED);
    private static final Set<Role> STAFF = Set.of(Role.ADMIN, Role.WAREHOUSE);

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductService productService;
    private final AddressService addressService;
    private final UserService userService;
    private final PricingService pricingService;
    private final StoreProperties storeProperties;
    private final OrderMapper orderMapper;

    public OrderService(OrderRepository orderRepository, CartService cartService, ProductService productService,
                        AddressService addressService,
                        UserService userService, PricingService pricingService, StoreProperties storeProperties,
                        OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.cartService = cartService;
        this.productService = productService;
        this.addressService = addressService;
        this.userService = userService;
        this.pricingService = pricingService;
        this.storeProperties = storeProperties;
        this.orderMapper = orderMapper;
    }

    // ===================== checkout =====================

    /**
     * Shows the full price of the customer's cart for an address and payment method, without placing anything.
     *
     * @throws OrderException 409 if the cart is empty, a line has a problem or COD is above its limit
     */
    public CheckoutPreviewResponse previewCheckout(Integer customerId, CheckoutRequest request) {
        log.info("start checkout preview for customer with id: {}", customerId);
        List<CartItem> lines = findCartLines(cartService.findCart(customerId));
        Address address = addressService.findUserAddress(request.getAddressId(), customerId);
        checkLines(lines);
        PriceBreakdown price = pricingService.calculate(subtotal(lines), BigDecimal.ZERO,
                address.getGovernorate(), request.getPaymentMethod());
        checkPaymentMethod(request.getPaymentMethod(), price.getTotal());

        CheckoutPreviewResponse response = new CheckoutPreviewResponse();
        response.setItems(lines.stream().map(this::toOrderLineResponse).toList());
        response.setPaymentMethod(request.getPaymentMethod());
        response.setShippingAddress(orderMapper.toShippingAddressResponse(address));
        response.setPrice(orderMapper.toPriceBreakdownResponse(price));
        response.setShippingZone(price.getShipping().getZone().getDisplayName());
        response.setEstimatedDeliveryDate(price.getShipping().getEstimatedDeliveryDate());
        return response;
    }

    /**
     * Places an order from the customer's whole cart. Everything happens in one transaction: if any check
     * fails, nothing is saved and no stock changes.
     *
     * <p>When two customers buy the last unit at the same moment, the {@code @Version} of the product makes
     * the second commit fail; GlobalExceptionHandler turns that into a 409, and the stock never goes below 0.
     *
     * @return the placed order
     * @throws OrderException 409 if the cart is empty, a product is unavailable or out of stock, or COD is
     *                        above its limit
     */
    @Transactional
    public OrderDetailsResponse placeOrder(Integer customerId, CheckoutRequest request) {
        log.info("start placing order for customer with id: {}", customerId);
        User customer = userService.findUser(customerId);
        Cart cart = cartService.findCart(customerId);
        List<CartItem> lines = findCartLines(cart);
        Address address = addressService.findUserAddress(request.getAddressId(), customerId);
        checkLines(lines);
        PriceBreakdown price = pricingService.calculate(subtotal(lines), BigDecimal.ZERO,
                address.getGovernorate(), request.getPaymentMethod());
        checkPaymentMethod(request.getPaymentMethod(), price.getTotal());

        OffsetDateTime now = OffsetDateTime.now(CAIRO);
        OrderStatus initialStatus = request.getPaymentMethod() == PaymentMethod.CASH_ON_DELIVERY
                ? OrderStatus.CONFIRMED
                : OrderStatus.PENDING_PAYMENT;
        Order order = Order.builder()
                .customer(customer)
                .status(initialStatus)
                .paymentMethod(request.getPaymentMethod())
                .shippingAddress(orderMapper.toShippingAddress(address))
                .subtotal(price.getSubtotal())
                .discount(price.getDiscount())
                .taxableAmount(price.getTaxableAmount())
                .vatAmount(price.getVatAmount())
                .shippingFee(price.getShippingFee())
                .codFee(price.getCodFee())
                .total(price.getTotal())
                .customerNotes(trimToNull(request.getNotes()))
                .placedAt(now)
                .confirmedAt(initialStatus == OrderStatus.CONFIRMED ? now : null)
                .build();

        for (CartItem line : lines) {
            Product product = line.getProduct();
            // the product's @Version makes this update fail if another order changed the stock meanwhile
            product.setInStock(product.getInStock() - line.getQuantity());
            order.addItem(OrderItem.builder()
                    .product(product)
                    .productName(product.getName())
                    .unitPrice(product.getPrice())
                    .quantity(line.getQuantity())
                    .lineTotal(lineTotal(line))
                    .build());
        }
        order.attachPayment(Payment.builder()
                .method(request.getPaymentMethod())
                .amount(price.getTotal())
                .status(PaymentStatus.PENDING)
                .build());

        Order savedOrder = orderRepository.save(order);
        // every line was ordered, so the cart is emptied (orphanRemoval deletes the rows)
        cart.getCartItems().clear();
        log.info("ORDER_EVENT placed: order {} for customer with id: {}, status {}, total {}",
                savedOrder.getId(), customerId, initialStatus, savedOrder.getTotal());
        return orderMapper.toOrderDetailsResponse(savedOrder);
    }

    // ===================== customer reads =====================

    /**
     * Finds the customer's own orders, newest first.
     *
     * @param status the status to filter by, or {@code null} for every status
     * @param size   the page size; a size above 100 is reduced to 100
     */
    public Page<OrderSummaryResponse> getMyOrders(Integer customerId, OrderStatus status, int page, int size) {
        log.info("start getting orders of customer with id: {}, status: {}, page: {}, size: {}",
                customerId, status, page, size);
        Pageable pageable = PageRequest.of(page, Math.min(size, MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "placedAt").and(Sort.by(Sort.Direction.DESC, "id")));
        Page<Order> orders = status == null
                ? orderRepository.findByCustomerId(customerId, pageable)
                : orderRepository.findByCustomerIdAndStatus(customerId, status, pageable);
        return orders.map(orderMapper::toOrderSummaryResponse);
    }

    /**
     * Finds one of the customer's own orders.
     *
     * @throws OrderException 404 if the order does not exist or belongs to another customer
     */
    public OrderDetailsResponse getMyOrder(Integer customerId, Integer orderId) {
        log.info("start getting order {} of customer with id: {}", orderId, customerId);
        return orderMapper.toOrderDetailsResponse(findOwnedOrder(customerId, orderId));
    }

    // ===================== staff reads =====================

    /**
     * Finds every customer's orders, newest first. Warehouse or admin.
     *
     * @param status the status to filter by, or {@code null} for every status
     * @param size   the page size; a size above 100 is reduced to 100
     */
    public Page<OrderSummaryResponse> getAllOrders(OrderStatus status, int page, int size) {
        log.info("start getting all orders, status: {}, page: {}, size: {}", status, page, size);
        Pageable pageable = PageRequest.of(page, Math.min(size, MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "placedAt").and(Sort.by(Sort.Direction.DESC, "id")));
        Page<Order> orders = status == null
                ? orderRepository.findAll(pageable)
                : orderRepository.findByStatus(status, pageable);
        return orders.map(orderMapper::toOrderSummaryResponse);
    }

    /**
     * Finds any order. Warehouse or admin.
     *
     * @throws OrderException 404 if the order does not exist
     */
    public OrderDetailsResponse getOrder(Integer orderId) {
        log.info("start getting order {}", orderId);
        return orderMapper.toOrderDetailsResponse(findOrder(orderId));
    }

    // ===================== cancellation =====================

    /**
     * Cancels one of the customer's own orders while it is PENDING_PAYMENT or CONFIRMED.
     *
     * @throws OrderException 404 if the order is not the customer's; 409 if it can no longer be cancelled;
     *                        400 if the reason is OTHER without a comment
     */
    @Transactional
    public OrderDetailsResponse cancelByCustomer(Integer customerId, Integer orderId, CancelOrderRequest request) {
        log.info("start cancelling order {} by customer with id: {}", orderId, customerId);
        Order order = findOwnedOrder(customerId, orderId);
        checkCancelRequest(order, request);
        if (!CUSTOMER_CANCELLABLE.contains(order.getStatus())) {
            throw cannotMove(order.getStatus(), OrderStatus.CANCELLED);
        }
        cancel(order, request, userService.findUser(customerId));
        return orderMapper.toOrderDetailsResponse(order);
    }

    /**
     * Cancels any order up to PROCESSING. Admins only.
     *
     * @throws OrderException 403 if the user is not an admin; 404 if the order does not exist;
     *                        409 if it can no longer be cancelled
     */
    @Transactional
    public OrderDetailsResponse cancelByAdmin(Integer adminId, Integer orderId, CancelOrderRequest request) {
        log.info("start cancelling order {} by admin with id: {}", orderId, adminId);
        User admin = findStaff(adminId, Set.of(Role.ADMIN));
        Order order = findOrder(orderId);
        checkCancelRequest(order, request);
        cancel(order, request, admin);
        return orderMapper.toOrderDetailsResponse(order);
    }

    /** Cancels the order, restores the stock of every item and refunds a paid payment, all in one transaction. */
    private void cancel(Order order, CancelOrderRequest request, User changedBy) {
        transition(order, OrderStatus.CANCELLED, changedBy);
        order.setCancelReason(request.getReason());
        order.setCancelComment(trimToNull(request.getComment()));
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setInStock(product.getInStock() + item.getQuantity());
        }
        Payment payment = order.getPayment();
        if (payment != null && payment.getStatus() == PaymentStatus.PAID) {
            // the simulated refund always succeeds
            payment.setStatus(PaymentStatus.REFUNDED);
            payment.setRefundedAmount(payment.getAmount());
            log.info("ORDER_EVENT refunded: order {}, amount {}", order.getId(), payment.getAmount());
        }
    }

    // ===================== staff status changes =====================

    /** CONFIRMED to PROCESSING: packing starts. Warehouse or admin. */
    @Transactional
    public OrderDetailsResponse startProcessing(Integer staffId, Integer orderId) {
        log.info("start processing order {} by staff with id: {}", orderId, staffId);
        User staff = findStaff(staffId, STAFF);
        Order order = findOrder(orderId);
        transition(order, OrderStatus.PROCESSING, staff);
        return orderMapper.toOrderDetailsResponse(order);
    }

    /**
     * PROCESSING to SHIPPED. Warehouse or admin.
     *
     * @throws OrderException 400 if the tracking number is missing
     */
    @Transactional
    public OrderDetailsResponse ship(Integer staffId, Integer orderId, String trackingNumber) {
        log.info("start shipping order {} by staff with id: {}", orderId, staffId);
        User staff = findStaff(staffId, STAFF);
        Order order = findOrder(orderId);
        if (trackingNumber == null || trackingNumber.isBlank()) {
            throw new OrderException("A tracking number is required to ship an order", HttpStatus.BAD_REQUEST);
        }
        transition(order, OrderStatus.SHIPPED, staff);
        order.setTrackingNumber(trackingNumber.trim());
        return orderMapper.toOrderDetailsResponse(order);
    }

    /** SHIPPED to DELIVERED: the courier confirms. A cash-on-delivery payment becomes PAID. Warehouse or admin. */
    @Transactional
    public OrderDetailsResponse markDelivered(Integer staffId, Integer orderId) {
        log.info("start delivering order {} by staff with id: {}", orderId, staffId);
        User staff = findStaff(staffId, STAFF);
        Order order = findOrder(orderId);
        transition(order, OrderStatus.DELIVERED, staff);
        Payment payment = order.getPayment();
        if (order.getPaymentMethod() == PaymentMethod.CASH_ON_DELIVERY && payment.getStatus() == PaymentStatus.PENDING) {
            payment.setStatus(PaymentStatus.PAID);
            payment.setPaidAt(order.getDeliveredAt());
        }
        return orderMapper.toOrderDetailsResponse(order);
    }

    /**
     * Moves an order to a new status if the lifecycle allows it and sets the matching timestamp.
     * This is the only method that changes an order's status after placement.
     *
     * @param changedBy the user who made the change, or {@code null} for the system (used for the log line)
     * @throws OrderException 409 if the lifecycle does not allow the change
     */
    public void transition(Order order, OrderStatus target, User changedBy) {
        OrderStatus from = order.getStatus();
        if (!from.canMoveTo(target)) {
            throw cannotMove(from, target);
        }
        OffsetDateTime now = OffsetDateTime.now(CAIRO);
        order.setStatus(target);
        switch (target) {
            case CONFIRMED -> order.setConfirmedAt(now);
            case SHIPPED -> order.setShippedAt(now);
            case DELIVERED -> order.setDeliveredAt(now);
            case CANCELLED -> order.setCancelledAt(now);
            default -> { }
        }
        // stands in for customer notifications in the core
        log.info("ORDER_EVENT {}: order {} moved from {} to {} by {}", target.name().toLowerCase(),
                order.getId(), from, target, changedBy == null ? "SYSTEM" : "user " + changedBy.getId());
    }

    // ===================== helpers =====================

    private List<CartItem> findCartLines(Cart cart) {
        List<CartItem> lines = cart.getCartItems();
        if (lines.isEmpty()) {
            throw new OrderException("Your cart is empty", HttpStatus.CONFLICT);
        }
        return lines;
    }

    /**
     * Finds one of the customer's own orders, with its items and payment.
     *
     * @throws OrderException 404 if the order does not exist or belongs to another customer
     */
    public Order findOwnedOrder(Integer customerId, Integer orderId) {
        return orderRepository.findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> orderNotFound(orderId));
    }

    private Order findOrder(Integer orderId) {
        return orderRepository.findWithItemsById(orderId).orElseThrow(() -> orderNotFound(orderId));
    }

    private User findStaff(Integer userId, Set<Role> allowedRoles) {
        User user = userService.findUser(userId);
        if (!allowedRoles.contains(user.getRole())) {
            throw new OrderException("You are not allowed to change this order", HttpStatus.FORBIDDEN);
        }
        return user;
    }

    /**
     * Blocks checkout while a line has a problem: its product is no longer visible, or the stock is now
     * below the quantity in the cart.
     */
    private void checkLines(List<CartItem> lines) {
        for (CartItem line : lines) {
            Product product = line.getProduct();
            if (!productService.isAvailable(product)) {
                throw new OrderException(product.getName() + " is no longer available. Remove it from your cart "
                        + "to continue.", HttpStatus.CONFLICT);
            }
            if (product.getInStock() < line.getQuantity()) {
                log.warn("product with id: {} has {} in stock, cart wants {}", product.getId(),
                        product.getInStock(), line.getQuantity());
                throw new OrderException("Only " + product.getInStock() + " units available", HttpStatus.CONFLICT);
            }
        }
    }

    private void checkPaymentMethod(PaymentMethod method, BigDecimal total) {
        if (method == PaymentMethod.CASH_ON_DELIVERY && total.compareTo(storeProperties.getCodMaxOrderTotal()) > 0) {
            throw new OrderException("Cash on delivery is available for orders up to "
                    + new DecimalFormat("#,##0").format(storeProperties.getCodMaxOrderTotal()) + " EGP",
                    HttpStatus.CONFLICT);
        }
    }

    private void checkCancelRequest(Order order, CancelOrderRequest request) {
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new OrderException("This order has already shipped. You can request a return after delivery.",
                    HttpStatus.CONFLICT);
        }
        if (request.getReason() == CancelReason.OTHER
                && (request.getComment() == null || request.getComment().isBlank())) {
            throw new OrderException("A comment is required when the reason is OTHER", HttpStatus.BAD_REQUEST);
        }
    }

    /** A cart line shown in the checkout preview, with its total at the current price. */
    private OrderLineResponse toOrderLineResponse(CartItem line) {
        OrderLineResponse response = orderMapper.toOrderLineResponse(line);
        response.setLineTotal(lineTotal(line));
        return response;
    }

    /** The current unit price times the quantity. */
    private static BigDecimal lineTotal(CartItem line) {
        return line.getProduct().getPrice().multiply(BigDecimal.valueOf(line.getQuantity()));
    }

    private static BigDecimal subtotal(List<CartItem> lines) {
        return lines.stream()
                .map(OrderService::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static OrderException orderNotFound(Integer orderId) {
        return new OrderException("Order with id: " + orderId + " not found", HttpStatus.NOT_FOUND);
    }

    private static OrderException cannotMove(OrderStatus from, OrderStatus to) {
        return new OrderException("Cannot move order from " + from + " to " + to, HttpStatus.CONFLICT);
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
