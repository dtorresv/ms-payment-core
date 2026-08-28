package com.payments.core.application.port.out;

import com.payments.core.domain.BankPaymentRequest;

public interface BankFacadeRepository {

    boolean registerPayment(BankPaymentRequest request);
}
