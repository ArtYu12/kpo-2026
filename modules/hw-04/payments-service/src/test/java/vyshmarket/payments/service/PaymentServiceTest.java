package vyshmarket.payments.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import vyshmarket.payments.repository.AccountRepository;
import vyshmarket.payments.repository.InboxRepository;
import vyshmarket.shared.config.RabbitConfiguration;
import vyshmarket.shared.model.PaymentRequest;
import vyshmarket.shared.model.PaymentResult;
import vyshmarket.shared.repository.OutboxRepository;

class PaymentServiceTest {

    private final InboxRepository inbox = mock(InboxRepository.class);
    private final AccountRepository accounts = mock(AccountRepository.class);
    private final OutboxRepository outbox = mock(OutboxRepository.class);
    private final PaymentService payments =
            new PaymentService(inbox, accounts, outbox);

    @Test
    void doesNothingWithEmptyInbox() {
        when(inbox.lockNext()).thenReturn(Optional.empty());

        assertFalse(payments.processNext());
        verifyNoInteractions(accounts, outbox);
    }

    @Test
    void reportsSuccessfulPayment() {
        testPayment(true);
    }

    @Test
    void reportsDeclinedPayment() {
        testPayment(false);
    }

    private void testPayment(final boolean paid) {
        UUID id = UUID.randomUUID();
        var event = new PaymentRequest(id, "student", BigDecimal.TEN);
        when(inbox.lockNext()).thenReturn(Optional.of(event));
        when(accounts.debit("student", BigDecimal.TEN)).thenReturn(paid);

        assertTrue(payments.processNext());
        verify(outbox).add(RabbitConfiguration.PAYMENT_RESULTS,
                new PaymentResult(id, paid));
        verify(inbox).markProcessed(id);
    }
}
