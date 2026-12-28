package com.mfrodriguez.commerce.orders.adapter.in.web;

import com.mfrodriguez.commerce.orders.application.port.in.ManageOrderUseCase;
import com.mfrodriguez.commerce.orders.application.port.in.PlaceOrderUseCase;
import com.mfrodriguez.commerce.orders.application.port.in.PlaceOrderUseCase.PlaceOrderCommand;
import com.mfrodriguez.commerce.orders.domain.Money;
import com.mfrodriguez.commerce.orders.domain.Order;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

/**
 * One endpoint per business operation instead of a generic PUT with a status field: a client asks
 * to ship an order, it doesn't get to declare it shipped.
 */
@RestController
@RequestMapping("/api/orders")
class OrderController {

    private final PlaceOrderUseCase placeOrder;
    private final ManageOrderUseCase manageOrder;

    OrderController(PlaceOrderUseCase placeOrder, ManageOrderUseCase manageOrder) {
        this.placeOrder = placeOrder;
        this.manageOrder = manageOrder;
    }

    @PostMapping
    ResponseEntity<OrderResponse> place(@Valid @RequestBody OrderRequests.PlaceOrder request) {
        Order order = placeOrder.place(new PlaceOrderCommand(request.customerId(), request.items().stream()
                .map(i -> new PlaceOrderCommand.Item(i.sku(), i.quantity()))
                .toList()));
        return ResponseEntity.created(URI.create("/api/orders/" + order.id())).body(OrderResponse.from(order));
    }

    @GetMapping("/{id}")
    OrderResponse get(@PathVariable("id") UUID id) {
        return OrderResponse.from(manageOrder.get(id));
    }

    @PostMapping("/{id}/payment")
    OrderResponse pay(@PathVariable("id") UUID id, @Valid @RequestBody OrderRequests.Payment request) {
        return OrderResponse.from(manageOrder.pay(id, Money.of(request.amount(), request.currency())));
    }

    @PostMapping("/{id}/preparation")
    OrderResponse startPreparation(@PathVariable("id") UUID id) {
        return OrderResponse.from(manageOrder.startPreparation(id));
    }

    @PostMapping("/{id}/shipment")
    OrderResponse ship(@PathVariable("id") UUID id, @Valid @RequestBody OrderRequests.Shipment request) {
        return OrderResponse.from(manageOrder.ship(id, request.trackingNumber()));
    }

    @PostMapping("/{id}/delivery")
    OrderResponse deliver(@PathVariable("id") UUID id) {
        return OrderResponse.from(manageOrder.deliver(id));
    }

    @PostMapping("/{id}/cancellation")
    OrderResponse cancel(@PathVariable("id") UUID id, @Valid @RequestBody OrderRequests.Cancellation request) {
        return OrderResponse.from(manageOrder.cancel(id, request.reason()));
    }
}
