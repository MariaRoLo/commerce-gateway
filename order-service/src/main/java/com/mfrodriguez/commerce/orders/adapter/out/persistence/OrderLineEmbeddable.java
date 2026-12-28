package com.mfrodriguez.commerce.orders.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public record OrderLineEmbeddable(
        @Column(name = "sku", nullable = false) String sku,
        @Column(name = "quantity", nullable = false) int quantity,
        @Column(name = "unit_price", nullable = false, precision = 19, scale = 4) BigDecimal unitPrice,
        @Column(name = "currency", nullable = false, length = 3) String currency) {
}
