package vyshmarket.payments.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import vyshmarket.shared.model.PaymentRequest;

// Stores incoming requests and keeps their order ids after processing
@Component
public final class InboxRepository {

    private final JdbcClient jdbcClient;

    public InboxRepository(final JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public void add(final PaymentRequest event) {
        jdbcClient.sql("""
                INSERT INTO payment_inbox (order_id, user_id, amount)
                VALUES (:orderId, :userId, :amount)
                ON CONFLICT (order_id) DO NOTHING
                """)
                .param("orderId", event.orderId())
                .param("userId", event.userId())
                .param("amount", event.amount())
                .update();
    }

    // Locks one pending request until the payment transaction ends
    public Optional<PaymentRequest> lockNext() {
        return jdbcClient.sql("""
                SELECT order_id, user_id, amount FROM payment_inbox
                WHERE processed = FALSE
                ORDER BY received_at, order_id
                LIMIT 1
                FOR UPDATE SKIP LOCKED
                """)
                .query(PaymentRequest.class)
                .optional();
    }

    public void markProcessed(final UUID orderId) {
        jdbcClient.sql("""
                UPDATE payment_inbox SET processed = TRUE
                WHERE order_id = :orderId
                """)
                .param("orderId", orderId)
                .update();
    }
}
