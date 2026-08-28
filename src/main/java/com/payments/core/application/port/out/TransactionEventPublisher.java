package com.payments.core.application.port.out;

import com.payments.core.domain.TransactionEvent;

public interface TransactionEventPublisher {

    void publish(TransactionEvent event);
}
