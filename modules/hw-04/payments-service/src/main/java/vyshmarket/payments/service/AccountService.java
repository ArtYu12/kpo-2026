package vyshmarket.payments.service;

import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import vyshmarket.payments.model.Account;
import vyshmarket.payments.repository.AccountRepository;
import vyshmarket.shared.exception.ApplicationException;
import vyshmarket.shared.service.InputValidator;

// Handles account operations
@Service
public final class AccountService {

    private final AccountRepository accounts;
    private final InputValidator validator;

    public AccountService(
            final AccountRepository accounts, final InputValidator validator
    ) {
        this.accounts = accounts;
        this.validator = validator;
    }

    public Account create(final String userId) {
        validator.checkUserId(userId);
        return accounts.create(userId).orElseThrow(() ->
                new ApplicationException(HttpStatus.CONFLICT,
                        "Account already exists"));
    }

    public Account find(final String userId) {
        validator.checkUserId(userId);
        return accounts.find(userId).orElseThrow(this::accountNotFound);
    }

    public Account deposit(final String userId, final BigDecimal amount) {
        validator.checkUserId(userId);
        validator.checkAmount(amount);
        return accounts.deposit(userId, amount)
                .orElseThrow(this::accountNotFound);
    }

    private ApplicationException accountNotFound() {
        return new ApplicationException(HttpStatus.NOT_FOUND,
                "Account not found");
    }
}
