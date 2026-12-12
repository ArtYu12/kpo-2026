package vyshmarket.shared.model;

import java.math.BigDecimal;
import java.util.UUID;

// Requests a debit for one order
public record PaymentRequest(UUID orderId, String userId, BigDecimal amount) {
}
