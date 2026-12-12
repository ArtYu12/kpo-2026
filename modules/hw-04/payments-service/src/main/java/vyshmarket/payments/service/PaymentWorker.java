package vyshmarket.payments.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

// Runs queued payments in short batches
@Service
public final class PaymentWorker {

    private static final int BATCH_SIZE = 20;

    private final PaymentService payments;

    public PaymentWorker(final PaymentService payments) {
        this.payments = payments;
    }

    @Scheduled(fixedDelayString = "${inbox.delay-ms:500}")
    public void processPending() {
        for (int i = 0; i < BATCH_SIZE; i++) {
            if (!payments.processNext()) {
                return;
            }
        }
    }
}
