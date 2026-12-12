package vyshmarket.gateway.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import vyshmarket.gateway.client.ServiceClient;

// Routes HTTP requests to the matching service
@RestController
public final class GatewayController {

    private final ServiceClient orders;
    private final ServiceClient payments;

    public GatewayController(
            @Qualifier("ordersClient") final ServiceClient orders,
            @Qualifier("paymentsClient") final ServiceClient payments
    ) {
        this.orders = orders;
        this.payments = payments;
    }

    @RequestMapping(path = {"/orders", "/orders/{id}"},
            method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<byte[]> orders(
            final HttpServletRequest request,
            @RequestBody(required = false) final byte[] body
    ) {
        return forward(orders, request, body);
    }

    @RequestMapping(path = {
        "/accounts", "/accounts/deposit", "/accounts/balance"
    }, method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<byte[]> accounts(
            final HttpServletRequest request,
            @RequestBody(required = false) final byte[] body
    ) {
        return forward(payments, request, body);
    }

    private ResponseEntity<byte[]> forward(
            final ServiceClient client, final HttpServletRequest request,
            final byte[] body
    ) {
        return client.forward(HttpMethod.valueOf(request.getMethod()),
                request.getRequestURI(), request.getHeader("user_id"),
                request.getContentType(), body);
    }
}
