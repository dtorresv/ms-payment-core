package com.payments.core.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String DESCRIPTION =
            "Payment orchestration service. Generates a transaction id, publishes it to Kafka "
            + "asynchronously and registers the payment through the bank facade.";

    @Bean
    public OpenAPI paymentCoreOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("ms-payment-core API")
                        .version("1.0.0")
                        .description(DESCRIPTION)
                        .contact(new Contact().name("Dianelys Torres"))
                        .license(new License().name("MIT")));
    }
}
