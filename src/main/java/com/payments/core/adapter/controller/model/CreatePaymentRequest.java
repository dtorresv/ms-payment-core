package com.payments.core.adapter.controller.model;

import com.payments.core.domain.PaymentOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Payment order received from bff-payment")
public record CreatePaymentRequest(

        @Schema(example = "4321", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "must not be null")
        @Positive(message = "must be positive")
        Long customerId,

        @Schema(example = "15990.00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "must not be null")
        @DecimalMin(value = "0.01", message = "must be greater than zero")
        @Digits(integer = 15, fraction = 2, message = "must have at most 2 decimals")
        BigDecimal amount,

        @Schema(example = "Online payment", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "must not be blank")
        String reason,

        @Schema(example = "https://payments.example.com/checkout/success",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "must not be blank")
        String urlResponseOk,

        @Schema(example = "https://payments.example.com/checkout/failure",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "must not be blank")
        String urlResponseNonOk) {

    public PaymentOrder toDomain() {
        return PaymentOrder.builder()
                .customerId(customerId)
                .amount(amount)
                .reason(reason)
                .urlResponseOk(urlResponseOk)
                .urlResponseNonOk(urlResponseNonOk)
                .build();
    }
}
