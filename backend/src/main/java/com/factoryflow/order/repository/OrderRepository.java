package com.factoryflow.order.repository;

import com.factoryflow.order.entity.Order;
import com.factoryflow.order.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    Optional<Order> findByOrderNumber(String orderNumber);

    Page<Order> findByBuyerId(UUID buyerId, Pageable pageable);

    List<Order> findByStatus(OrderStatus status);

    boolean existsByOrderNumber(String orderNumber);
}
