package org.route.nilemartspringboot.order.enums;

import java.util.Map;
import java.util.Set;

/**
 * The order lifecycle. {@link #canMoveTo(OrderStatus)} is the single place that knows which status
 * changes are allowed; who may trigger each change is checked by the order service.
 */
public enum OrderStatus {
    PENDING_PAYMENT, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED;

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = Map.of(
            PENDING_PAYMENT, Set.of(CONFIRMED, CANCELLED),
            CONFIRMED, Set.of(PROCESSING, CANCELLED),
            PROCESSING, Set.of(SHIPPED, CANCELLED),
            SHIPPED, Set.of(DELIVERED),
            DELIVERED, Set.of(),
            CANCELLED, Set.of());

    public boolean canMoveTo(OrderStatus target) {
        return ALLOWED.get(this).contains(target);
    }
}
