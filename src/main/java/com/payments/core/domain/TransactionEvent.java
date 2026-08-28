package com.payments.core.domain;

import lombok.Builder;
import lombok.Value;

import java.time.OffsetDateTime;

@Value
@Builder
public class TransactionEvent {

    String transactionId;
    Long customerId;
    OffsetDateTime createdAt;

    public static TransactionEvent of(String transactionId, Long customerId) {
        return TransactionEvent.builder()
                .transactionId(transactionId)
                .customerId(customerId)
                .createdAt(OffsetDateTime.now())
                .build();
    }
}
