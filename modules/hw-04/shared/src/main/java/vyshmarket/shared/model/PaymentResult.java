package vyshmarket.shared.model;

import java.util.UUID;

// Reports whether an order was paid
public record PaymentResult(UUID orderId, boolean paid) {
}
