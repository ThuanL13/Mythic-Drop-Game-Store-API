package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrderHistoryService {
    private final JdbcTemplate jdbc;

    public OrderHistoryService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record Summary(int orderId, LocalDateTime placedAt, int itemCount,
                          BigDecimal shipping, BigDecimal total) {}
    public record Item(int productId, String name, String imageUrl, int quantity, BigDecimal unitPrice,
                       BigDecimal discount, BigDecimal lineTotal) {}
    public record Receipt(Summary order, List<Item> items) {}

    // Checkout stores unit prices. Treat discount as a fixed amount per line (currently zero).
    private static final String BASE = """
        SELECT o.order_id, o.date, o.shipping_amount,
               COALESCE(SUM(l.quantity), 0) AS units,
               COALESCE(SUM(l.sales_price * l.quantity - l.discount), 0) + o.shipping_amount AS paid
        FROM orders o LEFT JOIN order_line_items l ON l.order_id = o.order_id
        WHERE o.user_id = ?
        """;
    private static final String SORT = """
         GROUP BY o.order_id, o.date, o.shipping_amount
         ORDER BY o.date DESC, o.order_id DESC
        """;

    private List<Summary> read(String sql, Object... args) {
        return jdbc.query(sql, (r, i) -> new Summary(r.getInt("order_id"),
                r.getTimestamp("date").toLocalDateTime(), r.getInt("units"),
                r.getBigDecimal("shipping_amount"), r.getBigDecimal("paid")), args);
    }

    public List<Summary> history(int userId) {
        return read(BASE + SORT, userId);
    }

    public Receipt detail(int userId, int orderId) {
        Summary order = read(BASE + " AND o.order_id = ? " + SORT, userId, orderId)
                .stream().findFirst().orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        List<Item> items = jdbc.query("""
                SELECT l.product_id, p.name, p.image_url, l.quantity, l.sales_price, l.discount,
                       l.sales_price * l.quantity - l.discount AS line_total
                FROM order_line_items l JOIN orders o ON l.order_id = o.order_id
                JOIN products p ON p.product_id = l.product_id
                WHERE o.user_id = ? AND o.order_id = ?
                ORDER BY l.order_line_item_id
                """, (r, i) -> new Item(r.getInt("product_id"), r.getString("name"), r.getString("image_url"),
                        r.getInt("quantity"), r.getBigDecimal("sales_price"),
                        r.getBigDecimal("discount"), r.getBigDecimal("line_total")), userId, orderId);
        return new Receipt(order, items);
    }
}
