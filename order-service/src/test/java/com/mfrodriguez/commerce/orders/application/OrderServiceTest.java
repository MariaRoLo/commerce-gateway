package com.mfrodriguez.commerce.orders.application;

import com.mfrodriguez.commerce.orders.application.port.in.PlaceOrderUseCase.PlaceOrderCommand;
import com.mfrodriguez.commerce.orders.application.port.out.OrderRepository;
import com.mfrodriguez.commerce.orders.domain.DomainException;
import com.mfrodriguez.commerce.orders.domain.Money;
import com.mfrodriguez.commerce.orders.domain.Order;
import com.mfrodriguez.commerce.orders.domain.OrderStatus;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Use cases tested with plain fakes: no Spring, no database, no mocking library. */
class OrderServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-15T10:00:00Z");

    private final Map<String, Money> prices = new HashMap<>(Map.of("BOTTLE-01", Money.of("45900", "COP")));
    private final FakeOrders orders = new FakeOrders();
    private final OrderService service = new OrderService(
            orders, sku -> Optional.ofNullable(prices.get(sku)), Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void takesThePriceFromTheCatalogAndKeepsIt() {
        UUID id = placeBottles(2).id();
        prices.put("BOTTLE-01", Money.of("99900", "COP"));
        assertEquals(Money.of("91800", "COP"), service.get(id).total());
    }

    @Test
    void rejectsAnUnknownSkuWithoutStoringAnything() {
        var command = new PlaceOrderCommand("customer-1", List.of(new PlaceOrderCommand.Item("NOPE", 1)));
        assertThrows(DomainException.class, () -> service.place(command));
        assertTrue(orders.stored.isEmpty());
    }

    @Test
    void storesEachChange() {
        UUID id = placeBottles(1).id();
        service.pay(id, Money.of("45900", "COP"));
        assertEquals(OrderStatus.PAID, service.get(id).status());
        assertEquals(NOW, service.get(id).snapshot().paidAt());
    }

    @Test
    void doesNotStoreAChangeTheDomainRejected() {
        UUID id = placeBottles(1).id();
        assertThrows(DomainException.class, () -> service.ship(id, "GUIA-123"));
        assertEquals(OrderStatus.CREATED, service.get(id).status());
    }

    @Test
    void failsForAnOrderThatDoesNotExist() {
        assertThrows(OrderNotFoundException.class, () -> service.cancel(UUID.randomUUID(), "Whatever"));
    }

    private Order placeBottles(int quantity) {
        return service.place(new PlaceOrderCommand("customer-1",
                List.of(new PlaceOrderCommand.Item("BOTTLE-01", quantity))));
    }

    private static class FakeOrders implements OrderRepository {

        final Map<UUID, Order.Snapshot> stored = new HashMap<>();

        @Override
        public Optional<Order> findById(UUID id) {
            return Optional.ofNullable(stored.get(id)).map(Order::restore);
        }

        @Override
        public Order save(Order order) {
            stored.put(order.id(), order.snapshot());
            return order;
        }
    }
}
