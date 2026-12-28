package com.mfrodriguez.commerce.orders.adapter.out.persistence;

import com.mfrodriguez.commerce.orders.application.ConcurrentOrderUpdateException;
import com.mfrodriguez.commerce.orders.application.port.out.OrderRepository;
import com.mfrodriguez.commerce.orders.domain.Order;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
class JpaOrderRepository implements OrderRepository {

    private final SpringDataOrderRepository repository;

    JpaOrderRepository(SpringDataOrderRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return repository.findById(id).map(OrderEntity::toDomain);
    }

    @Override
    public Order save(Order order) {
        try {
            return repository.saveAndFlush(OrderEntity.from(order)).toDomain();
        } catch (OptimisticLockingFailureException e) {
            throw new ConcurrentOrderUpdateException(order.id(), e);
        }
    }
}
