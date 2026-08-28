package com.payments.core.adapter.rest;

import com.payments.core.adapter.controller.model.ResponseRest;
import com.payments.core.adapter.rest.handler.RestTemplateErrorHandler;
import com.payments.core.adapter.rest.model.GenerateTransactionRestRequest;
import com.payments.core.adapter.rest.model.GenerateTransactionRestResponse;
import com.payments.core.adapter.rest.model.TransactionModelResponseRest;
import com.payments.core.application.port.out.TransactionRepository;
import com.payments.core.config.error.ErrorCode;
import com.payments.core.config.exception.BusinessException;
import com.payments.core.config.exception.DownstreamServiceException;
import com.payments.core.config.exception.InvalidDownstreamRequestException;
import com.payments.core.config.property.TransactionProperties;
import com.payments.core.domain.TransactionRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Repository
public class TransactionRestAdapter implements TransactionRepository {

    private final RestTemplate restTemplate;
    private final TransactionProperties properties;

    public TransactionRestAdapter(RestTemplate restTemplate,
                                   TransactionProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;

        Map<HttpStatus, BusinessException> exceptionsMap = Map.of(
                HttpStatus.BAD_REQUEST, new InvalidDownstreamRequestException(ErrorCode.INVALID_REQUEST)
        );
        this.restTemplate.setErrorHandler(new RestTemplateErrorHandler(exceptionsMap,
                new DownstreamServiceException(ErrorCode.TRANSACTION_SERVICE_UNAVAILABLE)));
    }

    @Override
    public String generateTransactionId(TransactionRequest request) {
        String url = properties.generateUrl();
        log.info("Requesting transaction id at {}", url);

        try {
            return Optional.of(restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    new HttpEntity<>(GenerateTransactionRestRequest.fromDomain(request)),
                    TransactionModelResponseRest.class))
                    .map(ResponseEntity::getBody)
                    .map(TransactionModelResponseRest::getData)
                    .map(GenerateTransactionRestResponse::transactionId)
                    .orElseThrow(() -> new DownstreamServiceException(ErrorCode.TRANSACTION_SERVICE_UNAVAILABLE));

        } catch (RestClientException ex) {
            log.error("Transaction service call failed: {}", ex.getMessage());
            throw new DownstreamServiceException(ErrorCode.TRANSACTION_SERVICE_UNAVAILABLE);
        }
    }
}
