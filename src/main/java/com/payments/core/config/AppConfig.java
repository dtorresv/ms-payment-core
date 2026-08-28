package com.payments.core.config;

import com.payments.core.config.property.RestClientProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.concurrent.Executor;

@Configuration
@RequiredArgsConstructor
public class AppConfig {

    private final RestClientProperties restClientProperties;

    @Bean
    public RestTemplate buildRestTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofMillis(restClientProperties.getConnectTimeout()))
                .setReadTimeout(Duration.ofMillis(restClientProperties.getReadTimeout()))
                .build();
    }
    @Bean(name = "transactionEventExecutor")
    public Executor transactionEventExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("tx-event-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(20);
        executor.initialize();
        return executor;
    }
}
