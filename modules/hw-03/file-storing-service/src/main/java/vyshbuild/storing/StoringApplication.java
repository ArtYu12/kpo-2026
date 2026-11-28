package vyshbuild.storing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Starts the file storing service
@SpringBootApplication(proxyBeanMethods = false)
public final class StoringApplication {

    private StoringApplication() {
    }

    // Starts Spring Boot
    public static void main(final String[] args) {
        SpringApplication.run(StoringApplication.class, args);
    }
}
