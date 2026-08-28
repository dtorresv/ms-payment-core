package com.payments.core.application.usecase;

import com.payments.core.application.port.in.CreatePaymentCommand;
import com.payments.core.application.port.out.BankFacadeRepository;
import com.payments.core.application.port.out.TransactionRepository;
import com.payments.core.application.service.TransactionEventService;
import com.payments.core.config.error.ErrorCode;
import com.payments.core.config.exception.PaymentRejectedException;
import com.payments.core.config.property.TransactionProperties;
import com.payments.core.domain.BankPaymentRequest;
import com.payments.core.domain.PaymentOrder;
import com.payments.core.domain.PaymentResult;
import com.payments.core.domain.TransactionEvent;
import com.payments.core.domain.TransactionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreatePaymentUseCase implements CreatePaymentCommand {

    private final TransactionRepository transactionRepository;
    private final TransactionEventService transactionEventService;
    private final BankFacadeRepository bankFacadeRepository;
    private final TransactionProperties transactionProperties;

    @Override
    public PaymentResult execute(PaymentOrder order) {
        log.info("Creating payment for customer {}", order.getCustomerId());

        // 1. Transaction id
        String transactionId = transactionRepository.generateTransactionId(
                TransactionRequest.builder()
                        .customerId(order.getCustomerId())
                        .amount(order.getAmount())
                        .entity(transactionProperties.getEntity())
                        .build());
        log.info("Transaction id generated: {}", transactionId);

        // 2. Asynchronous event publication - must not block or break the payment
        transactionEventService.publishAsync(
                TransactionEvent.of(transactionId, order.getCustomerId()));

        // 3. Bank registration
        boolean registered = bankFacadeRepository.registerPayment(
                BankPaymentRequest.from(order, transactionId));

        if (!registered) {
            log.warn("Bank facade did not confirm payment for transaction {}", transactionId);
            throw new PaymentRejectedException(ErrorCode.PAYMENT_REJECTED);
        }

        log.info("Payment confirmed for transaction {}", transactionId);
        return PaymentResult.created(transactionId);
    }
}
