package vyshbuild.storing.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Registers common beans
@Configuration(proxyBeanMethods = false)
public final class StoringConfiguration {

    // Returns the system clock for submission dates
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
