package com.mfrodriguez.commerce.orders.domain;

/** A business rule was broken. The message is safe to show to API clients. */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }
}
