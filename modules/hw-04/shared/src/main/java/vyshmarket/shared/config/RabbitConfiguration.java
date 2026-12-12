package vyshmarket.shared.config;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Declares queues in both services so either service can start first
@Configuration(proxyBeanMethods = false)
public final class RabbitConfiguration {

    public static final String EXCHANGE = "vyshmarket.payments";
    public static final String PAYMENT_REQUESTS = "payment.requests";
    public static final String PAYMENT_RESULTS = "payment.results";

    @Bean
    public Declarables paymentTopology() {
        DirectExchange exchange = new DirectExchange(EXCHANGE);
        Queue requests = new Queue(PAYMENT_REQUESTS, true);
        Queue results = new Queue(PAYMENT_RESULTS, true);

        return new Declarables(exchange, requests, results,
                BindingBuilder.bind(requests).to(exchange)
                        .with(PAYMENT_REQUESTS),
                BindingBuilder.bind(results).to(exchange)
                        .with(PAYMENT_RESULTS));
    }
}
