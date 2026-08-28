package com.payments.core.domain;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class TransactionRequest {

    Long customerId;
    BigDecimal amount;
    String entity;
}
