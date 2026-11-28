package vyshbuild.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Starts the API gateway
@SpringBootApplication(proxyBeanMethods = false)
public final class GatewayApplication {

    private GatewayApplication() {
    }

    // Starts Spring Boot
    public static void main(final String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
