package vyshmarket.payments.model;

import java.math.BigDecimal;

// Shows the current balance of one user
public record Account(String userId, BigDecimal balance) {
}
