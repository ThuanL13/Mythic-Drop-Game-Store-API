package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.Order;

import java.util.List;
// Provides database operations for customer orders.
@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    // Retrieves all orders belonging to a specific customer.
    List<Order> findByUserId(int userId);
}
