package com.payments.core.adapter.rest.model;

import com.payments.core.domain.BankPaymentRequest;

import java.math.BigDecimal;

public record BankPaymentRestRequest(String transactionId,
                                     Long customerId,
                                     BigDecimal amount,
                                     String reason,
                                     String urlResponseOk,
                                     String urlResponseNonOk) {

    public static BankPaymentRestRequest fromDomain(BankPaymentRequest request) {
        return new BankPaymentRestRequest(
                request.getTransactionId(),
                request.getCustomerId(),
                request.getAmount(),
                request.getReason(),
                request.getUrlResponseOk(),
                request.getUrlResponseNonOk());
    }
}
