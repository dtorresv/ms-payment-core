package com.payments.core.domain;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class BankPaymentRequest {

    String transactionId;
    Long customerId;
    BigDecimal amount;
    String reason;
    String urlResponseOk;
    String urlResponseNonOk;

    public static BankPaymentRequest from(PaymentOrder order, String transactionId) {
        return BankPaymentRequest.builder()
                .transactionId(transactionId)
                .customerId(order.getCustomerId())
                .amount(order.getAmount())
                .reason(order.getReason())
                .urlResponseOk(order.getUrlResponseOk())
                .urlResponseNonOk(order.getUrlResponseNonOk())
                .build();
    }
}
