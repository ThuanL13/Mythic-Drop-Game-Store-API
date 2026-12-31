package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class OrderHistoryServiceTest {
    @Test
    void historyUsesSavedPricesAndOnlyReturnsOwnedOrders() {
        var ds = new DriverManagerDataSource("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
        var db = new JdbcTemplate(ds);
        db.execute("CREATE TABLE orders(order_id INT, user_id INT, date TIMESTAMP, shipping_amount DECIMAL(10,2))");
        db.execute("CREATE TABLE products(product_id INT, name VARCHAR(100), image_url VARCHAR(255), price DECIMAL(10,2))");
        db.execute("CREATE TABLE order_line_items(order_line_item_id INT, order_id INT, product_id INT, quantity INT, sales_price DECIMAL(10,2), discount DECIMAL(10,2))");
        db.update("INSERT INTO orders VALUES (1,7,CURRENT_TIMESTAMP,3),(2,8,CURRENT_TIMESTAMP,0)");
        db.update("INSERT INTO products VALUES (10,'Persona 4 Golden','persona-4-golden-pc.jpg',99.99)");
        db.update("INSERT INTO order_line_items VALUES (1,1,10,2,19.99,0),(2,2,10,1,39.99,0)");
        var service = new OrderHistoryService(db);
        assertTrue(service.history(9).isEmpty());
        assertEquals(1, service.history(7).size());
        var receipt = service.detail(7,1);
        assertEquals("persona-4-golden-pc.jpg", receipt.items().get(0).imageUrl());
        assertEquals(2, receipt.order().itemCount());
        assertEquals(0, new BigDecimal("42.98").compareTo(receipt.order().total()));
        assertEquals(0, new BigDecimal("19.99").compareTo(receipt.items().get(0).unitPrice()));
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> service.detail(8,1)).getStatusCode().value());
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> service.detail(7,99)).getStatusCode().value());
    }
}
