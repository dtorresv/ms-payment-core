package com.payments.core.config.property;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Component
@Validated
@ConfigurationProperties(prefix = "ms-payment-core.transaction")
public class TransactionProperties {

    @NotBlank
    private String baseUrl;

    @NotBlank
    private String generatePath;

    @NotBlank
    private String entity;

    public String generateUrl() {
        return baseUrl + generatePath;
    }
}
