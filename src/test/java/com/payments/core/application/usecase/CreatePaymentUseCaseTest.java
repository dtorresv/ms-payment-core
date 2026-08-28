package com.payments.core.application.usecase;

import com.payments.core.application.port.out.BankFacadeRepository;
import com.payments.core.application.port.out.TransactionRepository;
import com.payments.core.application.service.TransactionEventService;
import com.payments.core.config.error.ErrorCode;
import com.payments.core.config.exception.DownstreamServiceException;
import com.payments.core.config.exception.PaymentRejectedException;
import com.payments.core.config.property.TransactionProperties;
import com.payments.core.domain.BankPaymentRequest;
import com.payments.core.domain.PaymentOrder;
import com.payments.core.domain.PaymentResult;
import com.payments.core.domain.TransactionEvent;
import com.payments.core.domain.TransactionRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("CreatePaymentUseCase")
@ExtendWith(MockitoExtension.class)
class CreatePaymentUseCaseTest {

    private static final String TRANSACTION_ID = "TRX-3f9a12c4";

    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private TransactionEventService transactionEventService;
    @Mock
    private BankFacadeRepository bankFacadeRepository;

    private CreatePaymentUseCase useCase;

    @BeforeEach
    void setUp() {
        TransactionProperties properties = new TransactionProperties();
        properties.setBaseUrl("http://transaction-service");
        properties.setGeneratePath("/api/v1/transactions");
        properties.setEntity("PAYMENT_PLATFORM");

        useCase = new CreatePaymentUseCase(
                transactionRepository, transactionEventService, bankFacadeRepository, properties);
    }

    @Test
    @DisplayName("generates the transaction, publishes the event and registers the payment")
    void shouldCompleteHappyPath() {
        when(transactionRepository.generateTransactionId(any())).thenReturn(TRANSACTION_ID);
        when(transactionEventService.publishAsync(any()))
                .thenReturn(CompletableFuture.completedFuture(null));
        when(bankFacadeRepository.registerPayment(any())).thenReturn(true);

        PaymentResult result = useCase.execute(order());

        assertEquals(TRANSACTION_ID, result.getTransactionId());
        assertEquals(PaymentResult.STATUS_CREATED, result.getStatus());
        verify(transactionRepository, times(1)).generateTransactionId(any());
        verify(transactionEventService, times(1)).publishAsync(any());
        verify(bankFacadeRepository, times(1)).registerPayment(any());
    }

    @Test
    @DisplayName("tags the transaction request with the configured entity")
    void shouldSendConfiguredEntity() {
        when(transactionRepository.generateTransactionId(any())).thenReturn(TRANSACTION_ID);
        when(transactionEventService.publishAsync(any()))
                .thenReturn(CompletableFuture.completedFuture(null));
        when(bankFacadeRepository.registerPayment(any())).thenReturn(true);

        useCase.execute(order());

        ArgumentCaptor<TransactionRequest> captor =
                ArgumentCaptor.forClass(TransactionRequest.class);
        verify(transactionRepository).generateTransactionId(captor.capture());

        TransactionRequest sent = captor.getValue();
        assertEquals(4321L, sent.getCustomerId());
        assertEquals(new BigDecimal("15990.00"), sent.getAmount());
        assertEquals("PAYMENT_PLATFORM", sent.getEntity());
    }

    @Test
    @DisplayName("publishes an event carrying the generated transaction id")
    void shouldPublishGeneratedTransactionId() {
        when(transactionRepository.generateTransactionId(any())).thenReturn(TRANSACTION_ID);
        when(transactionEventService.publishAsync(any()))
                .thenReturn(CompletableFuture.completedFuture(null));
        when(bankFacadeRepository.registerPayment(any())).thenReturn(true);

        useCase.execute(order());

        ArgumentCaptor<TransactionEvent> captor = ArgumentCaptor.forClass(TransactionEvent.class);
        verify(transactionEventService).publishAsync(captor.capture());

        assertEquals(TRANSACTION_ID, captor.getValue().getTransactionId());
        assertEquals(4321L, captor.getValue().getCustomerId());
    }

    @Test
    @DisplayName("forwards the transaction id and the original order to the bank facade")
    void shouldForwardEverythingToTheFacade() {
        when(transactionRepository.generateTransactionId(any())).thenReturn(TRANSACTION_ID);
        when(transactionEventService.publishAsync(any()))
                .thenReturn(CompletableFuture.completedFuture(null));
        when(bankFacadeRepository.registerPayment(any())).thenReturn(true);

        useCase.execute(order());

        ArgumentCaptor<BankPaymentRequest> captor =
                ArgumentCaptor.forClass(BankPaymentRequest.class);
        verify(bankFacadeRepository).registerPayment(captor.capture());

        BankPaymentRequest sent = captor.getValue();
        assertEquals(TRANSACTION_ID, sent.getTransactionId());
        assertEquals(4321L, sent.getCustomerId());
        assertEquals("Online payment", sent.getReason());
        assertEquals("https://example.com/ok", sent.getUrlResponseOk());
        assertEquals("https://example.com/nok", sent.getUrlResponseNonOk());
    }

    @Test
    @DisplayName("rejects the payment when the bank facade does not confirm it")
    void shouldFailWhenFacadeDoesNotConfirm() {
        when(transactionRepository.generateTransactionId(any())).thenReturn(TRANSACTION_ID);
        when(transactionEventService.publishAsync(any()))
                .thenReturn(CompletableFuture.completedFuture(null));
        when(bankFacadeRepository.registerPayment(any())).thenReturn(false);

        PaymentRejectedException exception =
                assertThrows(PaymentRejectedException.class, () -> useCase.execute(order()));

        assertEquals(ErrorCode.PAYMENT_REJECTED, exception.getErrorCode());
    }

    @Test
    @DisplayName("does not publish or call the bank when the transaction id cannot be generated")
    void shouldStopWhenTransactionServiceFails() {
        when(transactionRepository.generateTransactionId(any()))
                .thenThrow(new DownstreamServiceException(ErrorCode.TRANSACTION_SERVICE_UNAVAILABLE));

        assertThrows(DownstreamServiceException.class, () -> useCase.execute(order()));

        verify(transactionEventService, never()).publishAsync(any());
        verify(bankFacadeRepository, never()).registerPayment(any());
    }

    private PaymentOrder order() {
        return PaymentOrder.builder()
                .customerId(4321L)
                .amount(new BigDecimal("15990.00"))
                .reason("Online payment")
                .urlResponseOk("https://example.com/ok")
                .urlResponseNonOk("https://example.com/nok")
                .build();
    }
}
