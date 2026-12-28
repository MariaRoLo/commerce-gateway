package com.mfrodriguez.commerce.orders.application;

import com.mfrodriguez.commerce.orders.application.port.in.ManageOrderUseCase;
import com.mfrodriguez.commerce.orders.application.port.in.PlaceOrderUseCase;
import com.mfrodriguez.commerce.orders.application.port.out.OrderRepository;
import com.mfrodriguez.commerce.orders.application.port.out.PriceCatalog;
import com.mfrodriguez.commerce.orders.domain.DomainException;
import com.mfrodriguez.commerce.orders.domain.Money;
import com.mfrodriguez.commerce.orders.domain.Order;
import com.mfrodriguez.commerce.orders.domain.OrderLine;

import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Coordinates: load, ask the domain to act, save. Business rules live in {@link Order}, not here.
 * It has no Spring annotations; {@code OrderConfiguration} wires it.
 */
public class OrderService implements PlaceOrderUseCase, ManageOrderUseCase {

    private final OrderRepository orders;
    private final PriceCatalog catalog;
    private final Clock clock;

    public OrderService(OrderRepository orders, PriceCatalog catalog, Clock clock) {
        this.orders = orders;
        this.catalog = catalog;
        this.clock = clock;
    }

    @Override
    public Order place(PlaceOrderCommand command) {
        List<OrderLine> lines = command.items().stream()
                .map(item -> new OrderLine(item.sku(), item.quantity(), currentPrice(item.sku())))
                .toList();
        return orders.save(Order.place(UUID.randomUUID(), command.customerId(), lines, clock.instant()));
    }

    @Override
    public Order get(UUID id) {
        return orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Override
    public Order pay(UUID id, Money amount) {
        return change(id, order -> order.pay(amount, clock.instant()));
    }

    @Override
    public Order startPreparation(UUID id) {
        return change(id, Order::startPreparation);
    }

    @Override
    public Order ship(UUID id, String trackingNumber) {
        return change(id, order -> order.ship(trackingNumber));
    }

    @Override
    public Order deliver(UUID id) {
        return change(id, Order::deliver);
    }

    @Override
    public Order cancel(UUID id, String reason) {
        return change(id, order -> order.cancel(reason));
    }

    private Order change(UUID id, Consumer<Order> action) {
        Order order = get(id);
        action.accept(order);
        return orders.save(order);
    }

    private Money currentPrice(String sku) {
        return catalog.priceOf(sku).orElseThrow(() -> new DomainException("SKU %s is not available".formatted(sku)));
    }
}
