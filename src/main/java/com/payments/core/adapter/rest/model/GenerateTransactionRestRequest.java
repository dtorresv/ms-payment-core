package com.payments.core.adapter.rest.model;

import com.payments.core.domain.TransactionRequest;

import java.math.BigDecimal;

public record GenerateTransactionRestRequest(Long customerId, BigDecimal amount, String entity) {

    public static GenerateTransactionRestRequest fromDomain(TransactionRequest request) {
        return new GenerateTransactionRestRequest(
                request.getCustomerId(), request.getAmount(), request.getEntity());
    }
}
