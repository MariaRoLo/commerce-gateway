package com.mfrodriguez.commerce.orders.adapter.out.catalog;

import com.mfrodriguez.commerce.orders.application.port.out.PriceCatalog;
import com.mfrodriguez.commerce.orders.domain.Money;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/** Demo prices. A real adapter would ask a catalog service, and nothing outside this package would change. */
@Component
class InMemoryPriceCatalog implements PriceCatalog {

    private static final Map<String, Money> PRICES = Map.of(
            "BACKPACK-01", Money.of("189900", "COP"),
            "BOTTLE-01", Money.of("45900", "COP"),
            "UMBRELLA-01", Money.of("59900", "COP"));

    @Override
    public Optional<Money> priceOf(String sku) {
        return Optional.ofNullable(PRICES.get(sku));
    }
}
