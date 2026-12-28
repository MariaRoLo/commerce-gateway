package com.mfrodriguez.commerce.orders.application.port.out;

import com.mfrodriguez.commerce.orders.domain.Money;

import java.util.Optional;

public interface PriceCatalog {

    /** Empty when the SKU doesn't exist or isn't for sale. */
    Optional<Money> priceOf(String sku);
}
