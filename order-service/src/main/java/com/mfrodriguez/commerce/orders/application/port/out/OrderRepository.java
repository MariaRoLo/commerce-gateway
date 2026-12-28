package com.mfrodriguez.commerce.orders.application.port.out;

import com.mfrodriguez.commerce.orders.domain.Order;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    Optional<Order> findById(UUID id);

    /**
     * @throws com.mfrodriguez.commerce.orders.application.ConcurrentOrderUpdateException
     *         if the order was changed by someone else after it was read
     */
    Order save(Order order);
}
