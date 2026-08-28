package com.payments.core.adapter.rest.exception;


import com.payments.core.config.error.ErrorCode;
import com.payments.core.config.exception.BusinessException;

public class BankBadRequestException extends BusinessException {

    public BankBadRequestException(ErrorCode errorCode) {
        super(errorCode);
    }
}
