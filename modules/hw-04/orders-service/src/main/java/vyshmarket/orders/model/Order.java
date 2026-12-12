package vyshmarket.orders.model;

import java.math.BigDecimal;
import java.util.UUID;

// Shows an order and its payment status
public record Order(UUID id, String userId, BigDecimal amount,
                    String description, OrderStatus status) {
}
