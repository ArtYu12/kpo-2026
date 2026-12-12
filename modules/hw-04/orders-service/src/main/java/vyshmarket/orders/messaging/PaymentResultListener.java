package vyshmarket.orders.messaging;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import vyshmarket.orders.service.OrderService;
import vyshmarket.shared.config.RabbitConfiguration;
import vyshmarket.shared.model.PaymentResult;

// Receives payment results from RabbitMQ
@Service
public final class PaymentResultListener {

    private final OrderService orders;
    private final ObjectMapper objectMapper;

    public PaymentResultListener(
            final OrderService orders, final ObjectMapper objectMapper
    ) {
        this.orders = orders;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitConfiguration.PAYMENT_RESULTS)
    public void receive(final Message message) {
        PaymentResult result;
        try {
            result = objectMapper.readValue(message.getBody(),
                    PaymentResult.class);
        } catch (JacksonException exception) {
            throw new AmqpRejectAndDontRequeueException(
                    "Invalid payment result", exception);
        }
        if (result == null || result.orderId() == null) {
            throw new AmqpRejectAndDontRequeueException("Missing order id");
        }
        orders.applyPaymentResult(result);
    }
}
