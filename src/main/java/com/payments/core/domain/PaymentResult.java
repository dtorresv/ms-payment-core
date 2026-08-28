package com.payments.core.domain;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PaymentResult {

    public static final String STATUS_CREATED = "CREATED";

    String transactionId;
    String status;

    public static PaymentResult created(String transactionId) {
        return PaymentResult.builder()
                .transactionId(transactionId)
                .status(STATUS_CREATED)
                .build();
    }
}
