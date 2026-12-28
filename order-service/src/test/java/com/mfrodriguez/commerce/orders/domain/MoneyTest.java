package com.mfrodriguez.commerce.orders.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyTest {

    @Test
    void ignoresTrailingZerosWhenComparing() {
        assertEquals(Money.of("10", "USD"), Money.of("10.0000", "USD"));
    }

    @Test
    void rejectsWhatItCannotRepresentExactly() {
        assertThrows(DomainException.class, () -> Money.of("10.001", "USD"));
        assertThrows(DomainException.class, () -> Money.of("10.5", "JPY"));
    }

    @Test
    void rejectsNegativeAmountsAndUnknownCurrencies() {
        assertThrows(DomainException.class, () -> Money.of("-1", "USD"));
        assertThrows(DomainException.class, () -> Money.of("1", "PESOS"));
    }

    @Test
    void doesNotMixCurrencies() {
        assertThrows(DomainException.class, () -> Money.of("1", "USD").plus(Money.of("1", "COP")));
    }
}
