package vyshmarket.payments.messaging;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import vyshmarket.payments.repository.InboxRepository;
import vyshmarket.shared.config.RabbitConfiguration;
import vyshmarket.shared.exception.ApplicationException;
import vyshmarket.shared.model.PaymentRequest;
import vyshmarket.shared.service.InputValidator;

// Acknowledges valid requests after they are saved in the inbox
@Service
public final class PaymentRequestListener {

    private final InboxRepository inbox;
    private final ObjectMapper objectMapper;
    private final InputValidator validator;

    public PaymentRequestListener(
            final InboxRepository inbox,
            final ObjectMapper objectMapper,
            final InputValidator validator
    ) {
        this.inbox = inbox;
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    @RabbitListener(queues = RabbitConfiguration.PAYMENT_REQUESTS)
    public void receive(final Message message) {
        PaymentRequest event;
        try {
            event = objectMapper.readValue(message.getBody(),
                    PaymentRequest.class);
            if (event == null || event.orderId() == null) {
                throw new AmqpRejectAndDontRequeueException("Missing order id");
            }
            validator.checkUserId(event.userId());
            validator.checkAmount(event.amount());
        } catch (JacksonException | ApplicationException exception) {
            throw new AmqpRejectAndDontRequeueException(
                    "Invalid payment request", exception);
        }
        inbox.add(event);
    }
}
