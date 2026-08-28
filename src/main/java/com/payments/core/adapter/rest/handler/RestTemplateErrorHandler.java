package com.payments.core.adapter.rest.handler;

import com.payments.core.config.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.ResponseErrorHandler;

import java.io.IOException;
import java.util.Map;

public final class RestTemplateErrorHandler implements ResponseErrorHandler {

    private final Map<HttpStatus, BusinessException> exceptionsMap;
    private final BusinessException defaultException;

    public RestTemplateErrorHandler(Map<HttpStatus, BusinessException> exceptionsMap,
                                     BusinessException defaultException) {
        this.exceptionsMap = exceptionsMap;
        this.defaultException = defaultException;
    }

    @Override
    public boolean hasError(ClientHttpResponse response) throws IOException {
        return response.getStatusCode().isError();
    }

    @Override
    public void handleError(ClientHttpResponse response) throws IOException {
        HttpStatus status = HttpStatus.resolve(response.getStatusCode().value());
        BusinessException exception = status != null ? exceptionsMap.get(status) : null;
        throw exception != null ? exception : defaultException;
    }
}
