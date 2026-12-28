package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.OrderLineItem;

import java.util.List;
// Provides database operations for individual order line items.
@Repository
public interface OrderLineItemRepository extends JpaRepository<OrderLineItem, Integer> {
    // Retrieves all purchased products belonging to an order.
    List<OrderLineItem> findByOrderId(int orderId);
}
