package com.mfrodriguez.commerce.orders.adapter.in.web;

import com.mfrodriguez.commerce.orders.domain.Money;
import com.mfrodriguez.commerce.orders.domain.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

record OrderResponse(
        UUID id,
        String customerId,
        String status,
        List<Line> lines,
        Amount total,
        Instant createdAt,
        Instant paidAt,
        String trackingNumber,
        String cancellationReason,
        boolean refundRequired) {

    record Line(String sku, int quantity, Amount unitPrice, Amount subtotal) {
    }

    record Amount(BigDecimal amount, String currency) {

        static Amount from(Money money) {
            return new Amount(money.amount(), money.currency().getCurrencyCode());
        }
    }

    static OrderResponse from(Order order) {
        Order.Snapshot s = order.snapshot();
        List<Line> lines = s.lines().stream()
                .map(l -> new Line(l.sku(), l.quantity(), Amount.from(l.unitPrice()), Amount.from(l.subtotal())))
                .toList();
        return new OrderResponse(s.id(), s.customerId(), s.status().name(), lines, Amount.from(order.total()),
                s.createdAt(), s.paidAt(), s.trackingNumber(), s.cancellationReason(), order.refundRequired());
    }
}
