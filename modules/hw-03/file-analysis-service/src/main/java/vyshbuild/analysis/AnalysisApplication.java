package vyshbuild.analysis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Starts the file analysis service
@SpringBootApplication(proxyBeanMethods = false)
public final class AnalysisApplication {

    private AnalysisApplication() {
    }

    // Starts Spring Boot
    public static void main(final String[] args) {
        SpringApplication.run(AnalysisApplication.class, args);
    }
}
