package vyshmarket.orders.controller;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import vyshmarket.orders.model.CreateOrderRequest;
import vyshmarket.orders.model.Order;
import vyshmarket.orders.service.OrderService;

// Exposes the order API
@RestController
@RequestMapping("/orders")
public final class OrderController {

    private final OrderService orders;

    public OrderController(final OrderService orders) {
        this.orders = orders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(
            @RequestHeader("user_id") final String userId,
            @RequestBody final CreateOrderRequest request
    ) {
        return orders.create(userId, request);
    }

    @GetMapping
    public List<Order> findAll(@RequestHeader("user_id") final String userId) {
        return orders.findAll(userId);
    }

    @GetMapping("/{id}")
    public Order findById(
            @RequestHeader("user_id") final String userId,
            @PathVariable("id") final UUID id
    ) {
        return orders.findById(userId, id);
    }
}
