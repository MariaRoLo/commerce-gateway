package com.mfrodriguez.commerce.orders.application;

import java.util.UUID;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(UUID id) {
        super("Order %s does not exist".formatted(id));
    }
}
