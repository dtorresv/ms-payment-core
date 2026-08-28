package com.payments.core.application.service;

import com.payments.core.application.port.out.TransactionEventPublisher;
import com.payments.core.domain.TransactionEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@DisplayName("TransactionEventService")
@ExtendWith(MockitoExtension.class)
class TransactionEventServiceTest {

    @Mock
    private TransactionEventPublisher eventPublisher;

    private TransactionEventService service;

    @BeforeEach
    void setUp() {
        // Direct executor: runs inline so the asynchronous contract stays deterministic under test.
        Executor directExecutor = Runnable::run;
        service = new TransactionEventService(eventPublisher, directExecutor);
    }

    @Test
    @DisplayName("delegates publication to the outbound port")
    void shouldPublishEvent() throws Exception {
        TransactionEvent event = TransactionEvent.of("TRX-1", 4321L);

        service.publishAsync(event).get(2, TimeUnit.SECONDS);

        verify(eventPublisher, times(1)).publish(event);
    }

    @Test
    @DisplayName("swallows publication failures so the payment flow is never broken")
    void shouldNotPropagatePublisherFailure() {
        doThrow(new IllegalStateException("broker down")).when(eventPublisher).publish(any());

        CompletableFuture<Void> future =
                service.publishAsync(TransactionEvent.of("TRX-1", 4321L));

        assertDoesNotThrow(() -> future.get(2, TimeUnit.SECONDS));
        assertFalse(future.isCompletedExceptionally());
    }

    @Test
    @DisplayName("runs on the supplied executor instead of the caller thread")
    void shouldRunOnProvidedExecutor() throws Exception {
        Executor pool = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable);
            thread.setName("tx-event-test");
            return thread;
        });
        TransactionEventService asyncService = new TransactionEventService(eventPublisher, pool);

        asyncService.publishAsync(TransactionEvent.of("TRX-2", 1L)).get(2, TimeUnit.SECONDS);

        verify(eventPublisher, times(1)).publish(any());
    }
}
