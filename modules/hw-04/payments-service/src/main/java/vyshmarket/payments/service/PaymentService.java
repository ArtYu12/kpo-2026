package vyshmarket.payments.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vyshmarket.payments.repository.AccountRepository;
import vyshmarket.payments.repository.InboxRepository;
import vyshmarket.shared.config.RabbitConfiguration;
import vyshmarket.shared.model.PaymentResult;
import vyshmarket.shared.repository.OutboxRepository;

// Applies one incoming payment at a time
@Service
public class PaymentService {

    private final InboxRepository inbox;
    private final AccountRepository accounts;
    private final OutboxRepository outbox;

    public PaymentService(
            final InboxRepository inbox,
            final AccountRepository accounts,
            final OutboxRepository outbox
    ) {
        this.inbox = inbox;
        this.accounts = accounts;
        this.outbox = outbox;
    }

    // Commits the debit, result event, and inbox state together
    @Transactional
    public boolean processNext() {
        var pending = inbox.lockNext();
        if (pending.isEmpty()) {
            return false;
        }

        var event = pending.orElseThrow();
        boolean paid = accounts.debit(event.userId(), event.amount());
        outbox.add(RabbitConfiguration.PAYMENT_RESULTS,
                new PaymentResult(event.orderId(), paid));
        inbox.markProcessed(event.orderId());
        return true;
    }
}
