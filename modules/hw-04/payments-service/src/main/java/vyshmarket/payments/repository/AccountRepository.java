package vyshmarket.payments.repository;

import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import vyshmarket.payments.model.Account;

// Stores balances and updates them atomically
@Component
public final class AccountRepository {

    private final JdbcClient jdbcClient;

    public AccountRepository(final JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public Optional<Account> create(final String userId) {
        return jdbcClient.sql("""
                INSERT INTO accounts (user_id) VALUES (:userId)
                ON CONFLICT (user_id) DO NOTHING
                RETURNING user_id, balance
                """)
                .param("userId", userId)
                .query(Account.class)
                .optional();
    }

    public Optional<Account> find(final String userId) {
        return jdbcClient.sql("""
                SELECT user_id, balance FROM accounts WHERE user_id = :userId
                """)
                .param("userId", userId)
                .query(Account.class)
                .optional();
    }

    public Optional<Account> deposit(
            final String userId, final BigDecimal amount
    ) {
        return jdbcClient.sql("""
                UPDATE accounts SET balance = balance + :amount
                WHERE user_id = :userId
                RETURNING user_id, balance
                """)
                .param("userId", userId)
                .param("amount", amount)
                .query(Account.class)
                .optional();
    }

    // Checks the balance and debits it in one SQL statement
    public boolean debit(final String userId, final BigDecimal amount) {
        return jdbcClient.sql("""
                UPDATE accounts SET balance = balance - :amount
                WHERE user_id = :userId AND balance >= :amount
                """)
                .param("userId", userId)
                .param("amount", amount)
                .update() == 1;
    }
}
