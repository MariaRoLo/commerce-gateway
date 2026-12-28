package com.mfrodriguez.commerce.orders.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderTest {

    private static final Instant NOW = Instant.parse("2026-01-15T10:00:00Z");
    private static final Money TOTAL = Money.of("281700", "COP");

    @Test
    void totalAddsEveryLine() {
        assertEquals(TOTAL, newOrder().total());
    }

    @Test
    void goesThroughTheWholeLifecycle() {
        Order order = newOrder();
        order.pay(TOTAL, NOW);
        order.startPreparation();
        order.ship("GUIA-123");
        order.deliver();
        assertEquals(OrderStatus.DELIVERED, order.status());
        assertEquals("GUIA-123", order.snapshot().trackingNumber());
    }

    @Test
    void cannotBePreparedBeforePayment() {
        assertThrows(IllegalOrderTransitionException.class, () -> newOrder().startPreparation());
    }

    @Test
    void cannotBePaidTwice() {
        Order order = orderIn(OrderStatus.PAID);
        assertThrows(IllegalOrderTransitionException.class, () -> order.pay(TOTAL, NOW));
    }

    @Test
    void rejectsAPaymentThatDoesNotMatchTheTotal() {
        Order order = newOrder();
        assertThrows(DomainException.class, () -> order.pay(Money.of("281699", "COP"), NOW));
        assertThrows(DomainException.class, () -> order.pay(Money.of("281700", "USD"), NOW));
        assertEquals(OrderStatus.CREATED, order.status());
    }

    @Test
    void cannotShipWithoutTrackingNumber() {
        Order order = orderIn(OrderStatus.PREPARING);
        assertThrows(DomainException.class, () -> order.ship("  "));
        assertEquals(OrderStatus.PREPARING, order.status());
    }

    @ParameterizedTest
    @EnumSource(names = {"CREATED", "PAID", "PREPARING"})
    void canBeCancelledUntilItShips(OrderStatus status) {
        Order order = orderIn(status);
        order.cancel("Customer changed their mind");
        assertEquals(OrderStatus.CANCELLED, order.status());
    }

    @ParameterizedTest
    @EnumSource(names = {"SHIPPED", "DELIVERED", "CANCELLED"})
    void cannotBeCancelledAfterItShips(OrderStatus status) {
        Order order = orderIn(status);
        assertThrows(IllegalOrderTransitionException.class, () -> order.cancel("Too late"));
        assertEquals(status, order.status());
    }

    @Test
    void needsARefundOnlyWhenItWasPaidAndCancelled() {
        Order unpaid = newOrder();
        unpaid.cancel("Out of stock");
        assertFalse(unpaid.refundRequired());

        Order paid = orderIn(OrderStatus.PAID);
        assertFalse(paid.refundRequired());
        paid.cancel("Out of stock");
        assertTrue(paid.refundRequired());
    }

    @Test
    void rejectsInvalidOrders() {
        OrderLine line = new OrderLine("BOTTLE-01", 1, Money.of("10", "COP"));
        OrderLine dollars = new OrderLine("UMBRELLA-01", 1, Money.of("10", "USD"));
        assertThrows(DomainException.class, () -> place("customer-1", List.of()));
        assertThrows(DomainException.class, () -> place(" ", List.of(line)));
        assertThrows(DomainException.class, () -> place("customer-1", List.of(line, line)));
        assertThrows(DomainException.class, () -> place("customer-1", List.of(line, dollars)));
        assertThrows(DomainException.class, () -> new OrderLine("BOTTLE-01", 0, Money.of("10", "COP")));
    }

    private static Order newOrder() {
        return place("customer-1", List.of(
                new OrderLine("BACKPACK-01", 1, Money.of("189900", "COP")),
                new OrderLine("BOTTLE-01", 2, Money.of("45900", "COP"))));
    }

    private static Order place(String customerId, List<OrderLine> lines) {
        return Order.place(UUID.randomUUID(), customerId, lines, NOW);
    }

    /** Reaches the status through the real operations, so these tests can't start from an impossible order. */
    private static Order orderIn(OrderStatus status) {
        Order order = newOrder();
        switch (status) {
            case CREATED -> { }
            case CANCELLED -> order.cancel("Cancelled before");
            default -> {
                order.pay(TOTAL, NOW);
                if (status != OrderStatus.PAID) order.startPreparation();
                if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED) order.ship("GUIA-123");
                if (status == OrderStatus.DELIVERED) order.deliver();
            }
        }
        assertEquals(status, order.status());
        return order;
    }
}
