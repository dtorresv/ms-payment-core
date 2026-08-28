package com.payments.core.application.port.in;

import com.payments.core.domain.PaymentOrder;
import com.payments.core.domain.PaymentResult;

public interface CreatePaymentCommand {

    PaymentResult execute(PaymentOrder order);
}
