package vyshbuild.gateway.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import vyshbuild.gateway.client.AnalysisClient;
import vyshbuild.gateway.client.StoringClient;

// Registers clients of the services
@Configuration(proxyBeanMethods = false)
public final class GatewayConfiguration {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(2);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(60);

    // Returns the client of the file storing service
    @Bean
    public StoringClient storingClient(
            @Value("${services.storing-url}") final String storingUrl
    ) {
        return new StoringClient(restClient(storingUrl));
    }

    // Returns the client of the file analysis service
    @Bean
    public AnalysisClient analysisClient(
            @Value("${services.analysis-url}") final String analysisUrl
    ) {
        return new AnalysisClient(restClient(analysisUrl));
    }

    // Short connect timeout, so a stopped service is noticed quickly
    private static RestClient restClient(final String baseUrl) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT_TIMEOUT);
        factory.setReadTimeout(READ_TIMEOUT);
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }
}
