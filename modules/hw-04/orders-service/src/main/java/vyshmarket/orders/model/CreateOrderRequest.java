package vyshmarket.orders.model;

import java.math.BigDecimal;

public record CreateOrderRequest(BigDecimal amount, String description) {
}
