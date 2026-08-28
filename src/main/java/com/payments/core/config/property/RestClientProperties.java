package com.payments.core.config.property;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "ms-payment-core.rest-client")
public class RestClientProperties {

    private long connectTimeout = 2000L;

    private long readTimeout = 5000L;
}
