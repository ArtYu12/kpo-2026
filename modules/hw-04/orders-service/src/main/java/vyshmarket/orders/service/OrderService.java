package vyshmarket.orders.service;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vyshmarket.orders.model.CreateOrderRequest;
import vyshmarket.orders.model.Order;
import vyshmarket.orders.model.OrderStatus;
import vyshmarket.orders.repository.OrderRepository;
import vyshmarket.shared.config.RabbitConfiguration;
import vyshmarket.shared.exception.ApplicationException;
import vyshmarket.shared.model.PaymentRequest;
import vyshmarket.shared.model.PaymentResult;
import vyshmarket.shared.repository.OutboxRepository;
import vyshmarket.shared.service.InputValidator;

// Handles order operations
@Service
public class OrderService {

    private static final int DESCRIPTION_LENGTH = 500;

    private final OrderRepository orders;
    private final OutboxRepository outbox;
    private final InputValidator validator;

    public OrderService(
            final OrderRepository orders,
            final OutboxRepository outbox,
            final InputValidator validator
    ) {
        this.orders = orders;
        this.outbox = outbox;
        this.validator = validator;
    }

    // Saves the order and its payment request in one transaction
    @Transactional
    public Order create(final String userId, final CreateOrderRequest request) {
        validator.checkUserId(userId);
        validator.checkAmount(request.amount());
        String description = request.description();

        if (description == null || description.isBlank()
                || description.strip().length() > DESCRIPTION_LENGTH) {
            throw new ApplicationException(HttpStatus.BAD_REQUEST,
                    "Description must have 1 to 500 characters");
        }

        Order order = new Order(UUID.randomUUID(), userId, request.amount(),
                description.strip(), OrderStatus.NEW);
        orders.add(order);
        outbox.add(RabbitConfiguration.PAYMENT_REQUESTS,
                new PaymentRequest(order.id(), userId, order.amount()));
        return order;
    }

    public List<Order> findAll(final String userId) {
        validator.checkUserId(userId);
        return orders.findAll(userId);
    }

    public Order findById(final String userId, final UUID id) {
        validator.checkUserId(userId);
        return orders.findById(userId, id).orElseThrow(() ->
                new ApplicationException(HttpStatus.NOT_FOUND,
                        "Order not found"));
    }

    public void applyPaymentResult(final PaymentResult result) {
        OrderStatus status = result.paid()
                ? OrderStatus.FINISHED : OrderStatus.CANCELLED;
        orders.finish(result.orderId(), status);
    }
}
