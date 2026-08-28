package com.payments.core.domain;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class PaymentOrder {

    Long customerId;
    BigDecimal amount;
    String reason;
    String urlResponseOk;
    String urlResponseNonOk;
}
