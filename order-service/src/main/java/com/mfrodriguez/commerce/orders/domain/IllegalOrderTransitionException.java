package com.mfrodriguez.commerce.orders.domain;

public class IllegalOrderTransitionException extends DomainException {

    public IllegalOrderTransitionException(OrderStatus from, OrderStatus to) {
        super("Order cannot go from %s to %s".formatted(from, to));
    }
}
