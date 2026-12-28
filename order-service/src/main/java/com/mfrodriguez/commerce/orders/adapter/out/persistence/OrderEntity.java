package com.mfrodriguez.commerce.orders.adapter.out.persistence;

import com.mfrodriguez.commerce.orders.domain.Money;
import com.mfrodriguez.commerce.orders.domain.Order;
import com.mfrodriguez.commerce.orders.domain.OrderLine;
import com.mfrodriguez.commerce.orders.domain.OrderStatus;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Table mapping only. Kept apart from {@link Order} so the domain doesn't bend to what JPA needs. */
@Entity
@Table(name = "orders")
class OrderEntity {

    @Id
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    // Eager because an order is always read whole: its total depends on every line
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_lines", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "line_number")
    private List<OrderLineEmbeddable> lines = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "tracking_number")
    private String trackingNumber;

    @Column(name = "cancellation_reason")
    private String cancellationReason;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    protected OrderEntity() {
    }

    static OrderEntity from(Order order) {
        Order.Snapshot s = order.snapshot();
        OrderEntity e = new OrderEntity();
        e.id = s.id();
        e.customerId = s.customerId();
        s.lines().forEach(l -> e.lines.add(new OrderLineEmbeddable(
                l.sku(), l.quantity(), l.unitPrice().amount(), l.unitPrice().currency().getCurrencyCode())));
        e.createdAt = s.createdAt();
        e.status = s.status().name();
        e.paidAt = s.paidAt();
        e.trackingNumber = s.trackingNumber();
        e.cancellationReason = s.cancellationReason();
        e.version = s.version();
        return e;
    }

    Order toDomain() {
        List<OrderLine> domainLines = lines.stream()
                .map(l -> new OrderLine(l.sku(), l.quantity(), Money.of(l.unitPrice(), l.currency())))
                .toList();
        return Order.restore(new Order.Snapshot(id, customerId, domainLines, createdAt,
                OrderStatus.valueOf(status), paidAt, trackingNumber, cancellationReason, version));
    }
}
