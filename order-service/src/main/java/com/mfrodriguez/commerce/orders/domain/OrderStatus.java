package com.mfrodriguez.commerce.orders.domain;

import java.util.Set;

public enum OrderStatus {
    CREATED,
    PAID,
    PREPARING,
    SHIPPED,
    DELIVERED,
    CANCELLED;

    /**
     * The whole lifecycle in one place. SHIPPED deliberately has no way to CANCELLED: once the
     * carrier has the package, undoing the sale is a return, which is a different process.
     */
    public boolean canMoveTo(OrderStatus next) {
        return allowedNext().contains(next);
    }

    private Set<OrderStatus> allowedNext() {
        return switch (this) {
            case CREATED -> Set.of(PAID, CANCELLED);
            case PAID -> Set.of(PREPARING, CANCELLED);
            case PREPARING -> Set.of(SHIPPED, CANCELLED);
            case SHIPPED -> Set.of(DELIVERED);
            case DELIVERED, CANCELLED -> Set.of();
        };
    }
}
