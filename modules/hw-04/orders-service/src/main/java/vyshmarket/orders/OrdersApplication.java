package vyshmarket.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages = {
    "vyshmarket.orders", "vyshmarket.shared"
})
public class OrdersApplication {

    public static void main(final String[] args) {
        SpringApplication.run(OrdersApplication.class, args);
    }
}
