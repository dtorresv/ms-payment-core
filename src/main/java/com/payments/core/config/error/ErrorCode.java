package com.payments.core.config.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    INVALID_REQUEST("CORE-400", "The request is not valid", HttpStatus.BAD_REQUEST),
    PAYMENT_REJECTED("CORE-422", "The bank did not confirm the payment", HttpStatus.UNPROCESSABLE_ENTITY),
    TRANSACTION_SERVICE_UNAVAILABLE("CORE-502", "The transaction service is not available", HttpStatus.BAD_GATEWAY),
    BANK_FACADE_UNAVAILABLE("CORE-503", "The bank facade is not available", HttpStatus.BAD_GATEWAY),
    INTERNAL_ERROR("CORE-500", "Unexpected error", HttpStatus.INTERNAL_SERVER_ERROR),
    BANK_UNAVAILABLE("CORE-502", "The external bank is not available", HttpStatus.BAD_GATEWAY),
    BANK_BAD_REQUEST("CORE-400", "The external bank rejected the request as invalid", HttpStatus.BAD_REQUEST),
    BANK_NOT_FOUND("CORE-404", "The external bank endpoint was not found", HttpStatus.NOT_FOUND),
    BANK_TIMEOUT("CORE-408", "The external bank timed out", HttpStatus.REQUEST_TIMEOUT),
    BANK_INTERNAL_ERROR("FAC-500-BK", "The external bank had an internal error", HttpStatus.INTERNAL_SERVER_ERROR),;

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
