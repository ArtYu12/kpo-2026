package vyshmarket.shared.model;

import java.util.UUID;

// Stores an event that still needs to be sent
public record OutboxMessage(UUID id, String routingKey, String body) {
}
