package com.mfrodriguez.commerce.orders.application.port.in;

import com.mfrodriguez.commerce.orders.domain.Order;

import java.util.List;

public interface PlaceOrderUseCase {

    Order place(PlaceOrderCommand command);

    /** Carries no prices on purpose: the caller says what it wants, the catalog says what it costs. */
    record PlaceOrderCommand(String customerId, List<Item> items) {

        public record Item(String sku, int quantity) {
        }
    }
}
