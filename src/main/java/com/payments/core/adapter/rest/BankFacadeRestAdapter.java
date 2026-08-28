package com.payments.core.adapter.rest;

import com.payments.core.adapter.rest.exception.BankInternalErrorException;
import com.payments.core.adapter.rest.exception.BankNotFoundException;
import com.payments.core.adapter.rest.exception.BankTimeoutException;
import com.payments.core.adapter.rest.handler.RestTemplateErrorHandler;
import com.payments.core.adapter.rest.model.BankPaymentRestRequest;
import com.payments.core.application.port.out.BankFacadeRepository;
import com.payments.core.config.error.ErrorCode;
import com.payments.core.config.exception.BusinessException;
import com.payments.core.config.exception.DownstreamServiceException;
import com.payments.core.config.exception.InvalidDownstreamRequestException;
import com.payments.core.config.exception.PaymentRejectedException;
import com.payments.core.config.property.BankFacadeProperties;
import com.payments.core.domain.BankPaymentRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Repository
public class BankFacadeRestAdapter implements BankFacadeRepository {

    private final RestTemplate restTemplate;
    private final BankFacadeProperties properties;

    public BankFacadeRestAdapter(RestTemplate restTemplate,
                                  BankFacadeProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;

        Map<HttpStatus, BusinessException> exceptionsMap = Map.of(
                HttpStatus.BAD_REQUEST, new InvalidDownstreamRequestException(ErrorCode.INVALID_REQUEST),
                HttpStatus.UNPROCESSABLE_ENTITY, new PaymentRejectedException(ErrorCode.PAYMENT_REJECTED),
                HttpStatus.NOT_FOUND,  new BankNotFoundException(ErrorCode.BANK_NOT_FOUND),
                HttpStatus.REQUEST_TIMEOUT, new BankTimeoutException(ErrorCode.BANK_TIMEOUT),
                HttpStatus.INTERNAL_SERVER_ERROR, new BankInternalErrorException(ErrorCode.BANK_INTERNAL_ERROR)
        );
        this.restTemplate.setErrorHandler(new RestTemplateErrorHandler(exceptionsMap,
                new DownstreamServiceException(ErrorCode.BANK_FACADE_UNAVAILABLE)));
    }

    @Override
    public boolean registerPayment(BankPaymentRequest request) {
        String url = properties.createPaymentUrl();
        log.info("Calling bank facade at {} for transaction {}", url, request.getTransactionId());

        try {
            ResponseEntity<Void> response = restTemplate.postForEntity(
                    url, BankPaymentRestRequest.fromDomain(request), Void.class);

            boolean accepted = HttpStatus.CREATED.equals(response.getStatusCode());
            log.info("Bank facade responded {} for transaction {}",
                    response.getStatusCode(), request.getTransactionId());
            return accepted;

        } catch (RestClientException ex) {
            log.error("Bank facade call failed: {}", ex.getMessage());
            throw new DownstreamServiceException(ErrorCode.BANK_FACADE_UNAVAILABLE);
        }
    }
}
