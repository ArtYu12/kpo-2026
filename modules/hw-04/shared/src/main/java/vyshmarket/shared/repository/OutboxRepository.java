package vyshmarket.shared.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import vyshmarket.shared.model.OutboxMessage;

// Stores events in the same database as the business operation
@Component
public final class OutboxRepository {

    private static final int BATCH_SIZE = 20;

    private final JdbcClient jdbcClient;
    private final ObjectMapper objectMapper;

    public OutboxRepository(
            final JdbcClient jdbcClient,
            final ObjectMapper objectMapper
    ) {
        this.jdbcClient = jdbcClient;
        this.objectMapper = objectMapper;
    }

    public void add(final String routingKey, final Object event) {
        jdbcClient.sql("""
                INSERT INTO outbox (id, routing_key, body)
                VALUES (:id, :routingKey, :body)
                """)
                .param("id", UUID.randomUUID())
                .param("routingKey", routingKey)
                .param("body", objectMapper.writeValueAsString(event))
                .update();
    }

    public List<OutboxMessage> findPending() {
        return jdbcClient.sql("""
                SELECT id, routing_key, body FROM outbox
                ORDER BY created_at, id
                LIMIT :limit
                """)
                .param("limit", BATCH_SIZE)
                .query(OutboxMessage.class)
                .list();
    }

    public void remove(final UUID id) {
        jdbcClient.sql("DELETE FROM outbox WHERE id = :id")
                .param("id", id)
                .update();
    }
}
