package vyshmarket.gateway.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import vyshmarket.gateway.client.ServiceClient;

// Registers one client for each service
@Configuration(proxyBeanMethods = false)
public final class GatewayConfiguration {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(2);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(5);

    @Bean
    public ServiceClient ordersClient(
            @Value("${services.orders-url}") final String url
    ) {
        return createClient(url);
    }

    @Bean
    public ServiceClient paymentsClient(
            @Value("${services.payments-url}") final String url
    ) {
        return createClient(url);
    }

    private ServiceClient createClient(final String url) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT_TIMEOUT);
        factory.setReadTimeout(READ_TIMEOUT);

        return new ServiceClient(RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .build());
    }
}
