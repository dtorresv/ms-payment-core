package com.payments.core.application.port.out;

import com.payments.core.domain.TransactionRequest;

public interface TransactionRepository {

    String generateTransactionId(TransactionRequest request);
}
