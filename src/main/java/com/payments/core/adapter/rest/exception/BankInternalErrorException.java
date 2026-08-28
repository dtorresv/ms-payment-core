package com.payments.core.adapter.rest.exception;


import com.payments.core.config.error.ErrorCode;
import com.payments.core.config.exception.BusinessException;

public class BankInternalErrorException extends BusinessException {

    public BankInternalErrorException(ErrorCode errorCode) {
        super(errorCode);
    }
}
