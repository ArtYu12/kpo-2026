package vyshmarket.payments.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import vyshmarket.payments.model.Account;
import vyshmarket.payments.model.DepositRequest;
import vyshmarket.payments.service.AccountService;

// Exposes the account API
@RestController
@RequestMapping("/accounts")
public final class AccountController {

    private final AccountService accounts;

    public AccountController(final AccountService accounts) {
        this.accounts = accounts;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Account create(@RequestHeader("user_id") final String userId) {
        return accounts.create(userId);
    }

    @GetMapping("/balance")
    public Account balance(@RequestHeader("user_id") final String userId) {
        return accounts.find(userId);
    }

    @PostMapping("/deposit")
    public Account deposit(
            @RequestHeader("user_id") final String userId,
            @RequestBody final DepositRequest request
    ) {
        return accounts.deposit(userId, request.amount());
    }
}
