package com.mfrodriguez.commerce.orders.application.port.in;

import com.mfrodriguez.commerce.orders.domain.Money;
import com.mfrodriguez.commerce.orders.domain.Order;

import java.util.UUID;

/** Everything that can happen to an order after it was placed. */
public interface ManageOrderUseCase {

    Order get(UUID id);

    Order pay(UUID id, Money amount);

    Order startPreparation(UUID id);

    Order ship(UUID id, String trackingNumber);

    Order deliver(UUID id);

    Order cancel(UUID id, String reason);
}
