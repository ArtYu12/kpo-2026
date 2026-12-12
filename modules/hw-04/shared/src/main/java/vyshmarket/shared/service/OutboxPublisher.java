package vyshmarket.shared.service;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import vyshmarket.shared.config.RabbitConfiguration;
import vyshmarket.shared.model.OutboxMessage;
import vyshmarket.shared.repository.OutboxRepository;

// Retries pending events until RabbitMQ confirms delivery to the queue
@Service
public final class OutboxPublisher {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(OutboxPublisher.class);
    private static final int CONFIRM_TIMEOUT = 5;

    private final OutboxRepository outbox;
    private final RabbitTemplate rabbitTemplate;

    public OutboxPublisher(
            final OutboxRepository outbox,
            final RabbitTemplate rabbitTemplate
    ) {
        this.outbox = outbox;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelayString = "${outbox.delay-ms:1000}")
    public void publishPending() {
        for (OutboxMessage event : outbox.findPending()) {
            try {
                send(event);
                outbox.remove(event.id());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception exception) {
                LOGGER.warn("Could not publish event {}", event.id(),
                        exception);
                return;
            }
        }
    }

    private void send(final OutboxMessage event) throws Exception {
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        properties.setMessageId(event.id().toString());
        Message message = new Message(
                event.body().getBytes(StandardCharsets.UTF_8), properties);
        CorrelationData correlation = new CorrelationData();

        rabbitTemplate.send(RabbitConfiguration.EXCHANGE, event.routingKey(),
                message, correlation);

        var confirmation = correlation.getFuture().get(
                CONFIRM_TIMEOUT, TimeUnit.SECONDS);
        if (!confirmation.ack() || correlation.getReturned() != null) {
            throw new IllegalStateException("RabbitMQ did not enqueue event");
        }
    }
}
