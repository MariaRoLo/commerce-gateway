package com.mfrodriguez.commerce.orders.domain;

import java.util.Objects;

/** The unit price is a snapshot taken when the order was placed: later catalog changes don't affect it. */
public record OrderLine(String sku, int quantity, Money unitPrice) {

    public OrderLine {
        if (sku == null || sku.isBlank()) {
            throw new DomainException("SKU is required");
        }
        if (quantity < 1) {
            throw new DomainException("Quantity must be at least 1 for SKU " + sku);
        }
        Objects.requireNonNull(unitPrice, "unitPrice");
    }

    public Money subtotal() {
        return unitPrice.times(quantity);
    }
}
