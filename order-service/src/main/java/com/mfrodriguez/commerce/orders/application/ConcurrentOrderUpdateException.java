package com.mfrodriguez.commerce.orders.application;

import java.util.UUID;

public class ConcurrentOrderUpdateException extends RuntimeException {

    public ConcurrentOrderUpdateException(UUID id, Throwable cause) {
        super("Order %s was changed by another request; read it again and retry".formatted(id), cause);
    }
}
