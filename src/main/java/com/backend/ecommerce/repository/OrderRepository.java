package com.backend.ecommerce.repository;

import com.backend.ecommerce.entity.Order;
import com.backend.ecommerce.entity.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // Find orders belonging to a specific user by traversing the User entity's ID
    List<Order> findByUserId(Long user_id);

    // Find orders by their current status
    List<Order> findByOrderStatus(OrderStatus orderStatus);
}
