package com.mfrodriguez.commerce.orders.adapter.in.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/** Request bodies. These annotations check the shape of the input; the business rules are in the domain. */
final class OrderRequests {

    private OrderRequests() {
    }

    record PlaceOrder(@NotBlank @Size(max = 100) String customerId,
                      @NotEmpty @Size(max = 100) List<@NotNull @Valid Item> items) {

        record Item(@NotBlank @Size(max = 60) String sku, @Min(1) @Max(1000) int quantity) {
        }
    }

    record Payment(@NotNull @Digits(integer = 15, fraction = 4) BigDecimal amount, @NotBlank String currency) {
    }

    record Shipment(@NotBlank @Size(max = 100) String trackingNumber) {
    }

    record Cancellation(@NotBlank @Size(max = 255) String reason) {
    }
}
