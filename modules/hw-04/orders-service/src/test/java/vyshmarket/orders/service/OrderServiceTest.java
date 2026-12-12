package vyshmarket.orders.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import vyshmarket.orders.model.CreateOrderRequest;
import vyshmarket.orders.model.OrderStatus;
import vyshmarket.orders.repository.OrderRepository;
import vyshmarket.shared.config.RabbitConfiguration;
import vyshmarket.shared.exception.ApplicationException;
import vyshmarket.shared.model.PaymentRequest;
import vyshmarket.shared.model.PaymentResult;
import vyshmarket.shared.repository.OutboxRepository;
import vyshmarket.shared.service.InputValidator;

class OrderServiceTest {

    private final OrderRepository repository = mock(OrderRepository.class);
    private final OutboxRepository outbox = mock(OutboxRepository.class);
    private final OrderService orders = new OrderService(
            repository, outbox, new InputValidator());

    @Test
    void savesNewOrderAndPaymentEvent() {
        var order = orders.create("student",
                new CreateOrderRequest(new BigDecimal("12.34"), " Book "));
        assertEquals(OrderStatus.NEW, order.status());
        assertEquals("Book", order.description());
        verify(repository).add(order);
        verify(outbox).add(RabbitConfiguration.PAYMENT_REQUESTS,
                new PaymentRequest(order.id(), "student", order.amount()));
    }

    @Test
    void rejectsBlankDescription() {
        assertThrows(ApplicationException.class, () -> orders.create("student",
                new CreateOrderRequest(BigDecimal.ONE, " ")));
        verifyNoInteractions(repository, outbox);
    }

    @Test
    void appliesBothPaymentOutcomes() {
        UUID id = UUID.randomUUID();

        orders.applyPaymentResult(new PaymentResult(id, true));
        orders.applyPaymentResult(new PaymentResult(id, false));

        verify(repository).finish(id, OrderStatus.FINISHED);
        verify(repository).finish(id, OrderStatus.CANCELLED);
    }
}
