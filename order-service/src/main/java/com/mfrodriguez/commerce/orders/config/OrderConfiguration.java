package com.mfrodriguez.commerce.orders.config;

import com.mfrodriguez.commerce.orders.application.OrderService;
import com.mfrodriguez.commerce.orders.application.port.out.OrderRepository;
import com.mfrodriguez.commerce.orders.application.port.out.PriceCatalog;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.Duration;

@Configuration
class OrderConfiguration {

    @Bean
    Clock clock() {
        // PostgreSQL stores microseconds; ticking at that precision keeps what we return equal to what we stored
        return Clock.tick(Clock.systemUTC(), Duration.ofNanos(1000));
    }

    @Bean
    OrderService orderService(OrderRepository orders, PriceCatalog catalog, Clock clock) {
        return new OrderService(orders, catalog, clock);
    }
}
