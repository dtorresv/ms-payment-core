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
@ConfigurationProperties(prefix = "ms-payment-core.bank-facade")
public class BankFacadeProperties {

    @NotBlank
    private String baseUrl;

    @NotBlank
    private String createPaymentPath;

    public String createPaymentUrl() {
        return baseUrl + createPaymentPath;
    }
}
