package com.payments.core.application.service;

import com.payments.core.application.port.out.TransactionEventPublisher;
import com.payments.core.domain.TransactionEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Service
public class TransactionEventService {

    private final TransactionEventPublisher eventPublisher;
    private final Executor eventExecutor;

    public TransactionEventService(TransactionEventPublisher eventPublisher,
                                   @Qualifier("transactionEventExecutor") Executor eventExecutor) {
        this.eventPublisher = eventPublisher;
        this.eventExecutor = eventExecutor;
    }

    public CompletableFuture<Void> publishAsync(TransactionEvent event) {
        log.info("Scheduling asynchronous publication of transaction {}", event.getTransactionId());

        return CompletableFuture
                .runAsync(() -> eventPublisher.publish(event), eventExecutor)
                .exceptionally(throwable -> {
                    log.error("Transaction event publication failed for {}: {}",
                            event.getTransactionId(), throwable.getMessage());
                    return null;
                });
    }
}
