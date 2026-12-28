package com.mfrodriguez.commerce.orders.domain;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Aggregate root. There are no setters: the only way to change an order is through a business
 * operation, and each one checks its own rules, so an order can't be left in an invalid state.
 */
public class Order {

    private final UUID id;
    private final String customerId;
    private final List<OrderLine> lines;
    private final Instant createdAt;
    private final Long version;

    private OrderStatus status;
    private Instant paidAt;
    private String trackingNumber;
    private String cancellationReason;

    private Order(Snapshot s) {
        this.id = Objects.requireNonNull(s.id(), "id");
        this.customerId = s.customerId();
        this.lines = List.copyOf(s.lines());
        this.createdAt = Objects.requireNonNull(s.createdAt(), "createdAt");
        this.status = Objects.requireNonNull(s.status(), "status");
        this.paidAt = s.paidAt();
        this.trackingNumber = s.trackingNumber();
        this.cancellationReason = s.cancellationReason();
        this.version = s.version();
    }

    public static Order place(UUID id, String customerId, List<OrderLine> lines, Instant now) {
        if (customerId == null || customerId.isBlank()) {
            throw new DomainException("Customer is required");
        }
        if (lines == null || lines.isEmpty()) {
            throw new DomainException("An order needs at least one line");
        }
        Set<String> skus = new HashSet<>();
        for (OrderLine line : lines) {
            if (!skus.add(line.sku())) {
                throw new DomainException("SKU %s is repeated; use a single line with the total quantity".formatted(line.sku()));
            }
        }
        Order order = new Order(new Snapshot(id, customerId, lines, now, OrderStatus.CREATED, null, null, null, null));
        order.total(); // fails here if the lines mix currencies
        return order;
    }

    /** Rebuilds an order that was already validated when it was stored. */
    public static Order restore(Snapshot snapshot) {
        return new Order(snapshot);
    }

    public void pay(Money amount, Instant now) {
        requireTransitionTo(OrderStatus.PAID);
        if (!total().equals(amount)) {
            throw new DomainException("Payment of %s does not match the order total of %s".formatted(amount, total()));
        }
        status = OrderStatus.PAID;
        paidAt = now;
    }

    public void startPreparation() {
        requireTransitionTo(OrderStatus.PREPARING);
        status = OrderStatus.PREPARING;
    }

    public void ship(String trackingNumber) {
        requireTransitionTo(OrderStatus.SHIPPED);
        if (trackingNumber == null || trackingNumber.isBlank()) {
            throw new DomainException("An order cannot be shipped without a tracking number");
        }
        this.trackingNumber = trackingNumber.strip();
        status = OrderStatus.SHIPPED;
    }

    public void deliver() {
        requireTransitionTo(OrderStatus.DELIVERED);
        status = OrderStatus.DELIVERED;
    }

    public void cancel(String reason) {
        requireTransitionTo(OrderStatus.CANCELLED);
        if (reason == null || reason.isBlank()) {
            throw new DomainException("A cancellation needs a reason");
        }
        cancellationReason = reason.strip();
        status = OrderStatus.CANCELLED;
    }

    /** Money was taken for an order that will never ship, so someone has to give it back. */
    public boolean refundRequired() {
        return status == OrderStatus.CANCELLED && paidAt != null;
    }

    public Money total() {
        return lines.stream().map(OrderLine::subtotal).reduce(Money::plus).orElseThrow();
    }

    private void requireTransitionTo(OrderStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalOrderTransitionException(status, next);
        }
    }

    public Snapshot snapshot() {
        return new Snapshot(id, customerId, lines, createdAt, status, paidAt, trackingNumber, cancellationReason, version);
    }

    public UUID id() {
        return id;
    }

    public OrderStatus status() {
        return status;
    }

    /**
     * The order's state as plain data, for adapters that store or display it.
     *
     * @param version null until first stored; used to detect that someone else changed the order meanwhile
     */
    public record Snapshot(
            UUID id,
            String customerId,
            List<OrderLine> lines,
            Instant createdAt,
            OrderStatus status,
            Instant paidAt,
            String trackingNumber,
            String cancellationReason,
            Long version) {
    }
}
