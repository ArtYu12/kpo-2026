package vyshmarket.orders.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import vyshmarket.orders.model.Order;
import vyshmarket.orders.model.OrderStatus;

// Stores orders in the orders database
@Component
public final class OrderRepository {

    private final JdbcClient jdbcClient;

    public OrderRepository(final JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public void add(final Order order) {
        jdbcClient.sql("""
                INSERT INTO orders (id, user_id, amount, description, status)
                VALUES (:id, :userId, :amount, :description, :status)
                """)
                .param("id", order.id())
                .param("userId", order.userId())
                .param("amount", order.amount())
                .param("description", order.description())
                .param("status", order.status().name())
                .update();
    }

    public List<Order> findAll(final String userId) {
        return jdbcClient.sql("""
                SELECT id, user_id, amount, description, status
                FROM orders
                WHERE user_id = :userId
                ORDER BY created_at DESC, id
                """)
                .param("userId", userId)
                .query(this::mapRow)
                .list();
    }

    public Optional<Order> findById(final String userId, final UUID id) {
        return jdbcClient.sql("""
                SELECT id, user_id, amount, description, status
                FROM orders
                WHERE id = :id AND user_id = :userId
                """)
                .param("id", id)
                .param("userId", userId)
                .query(this::mapRow)
                .optional();
    }

    // Applies the result only while the order is waiting for payment
    public void finish(final UUID id, final OrderStatus status) {
        jdbcClient.sql("""
                UPDATE orders SET status = :status
                WHERE id = :id AND status = 'NEW'
                """)
                .param("id", id)
                .param("status", status.name())
                .update();
    }

    private Order mapRow(final ResultSet row, final int number)
            throws SQLException {
        return new Order(
                row.getObject("id", UUID.class),
                row.getString("user_id"),
                row.getBigDecimal("amount"),
                row.getString("description"),
                OrderStatus.valueOf(row.getString("status"))
        );
    }
}
